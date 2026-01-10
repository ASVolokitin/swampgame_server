package com.swampgame.game.service;

import com.swampgame.game.api.dto.request.ChooseCardRequest;
import com.swampgame.game.api.dto.request.UseBoostRequest;
import com.swampgame.game.api.dto.response.WsLobbyUserResponse;
import com.swampgame.game.component.LobbyTaskManager;
import com.swampgame.game.component.WebSocketSessionRegistry;
import com.swampgame.game.domain.LobbyConstants;
import com.swampgame.game.domain.model.Card;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.domain.model.WebSocketGameSessionContext;
import com.swampgame.game.enums.GameBoost;
import com.swampgame.game.enums.WsEventType;
import com.swampgame.game.exception.BoostTypeSubstitutionAttemptException;
import com.swampgame.game.exception.CardsWereNotDealedException;
import com.swampgame.game.exception.ChosenCardIndexIsOutOfBounds;
import com.swampgame.game.exception.LobbyCacheNotFoundByIdException;
import com.swampgame.game.exception.PlayerAlreadyFoldedException;
import com.swampgame.game.exception.PlayerDoesNotOwnThisCardException;
import com.swampgame.game.exception.PlayerIllegalFoldException;
import com.swampgame.game.exception.PlayerNotInLobbyException;
import com.swampgame.game.exception.UnableToChooseCardException;
import com.swampgame.game.exception.UnableToGetBoostsByUserIdException;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;
import java.util.Set;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WSMessageProcessorService {

        private final LobbyCacheService lobbyCacheService;
        private final GameService gameService;
        private final WSMessageSenderService senderService;
        private final WebSocketSessionRegistry sessionRegistry;
        private final LobbyTaskManager taskManager;

        @MessageMapping("/lobby/selectCard")
        @SendToUser("/queue/private")
        public void processChosenCard(
                        @Payload ChooseCardRequest request,
                        SimpMessageHeaderAccessor accessor,
                        Principal principal) {

                WebSocketGameSessionContext context = sessionRegistry.getContext(accessor.getUser().getName());
                LobbyCache cache = lobbyCacheService.get(context.lobbyId());
                WsLobbyUserResponse<String> response = new WsLobbyUserResponse<String>();

                log.info("[WS RECEIVER] Choosing card (player {} from lobby {}, session {})",
                                context.userId(),
                                context.lobbyId(),
                                context.httpSessionId());

                Set<String> targetIds = sessionRegistry.getSessionsByLobbyAndUser(context.lobbyId(), context.userId());

                if (cache == null) {
                        response.setEventType(WsEventType.ERROR_GAME_LOBBY_NOT_FOUND);
                        response.setPayload(String.format("Lobby with id %d was not found", context.lobbyId()));
                        senderService.sendPrivateMessageToTargetSet(targetIds, response);
                        throw new LobbyCacheNotFoundByIdException(context.lobbyId());
                }

                response.setLobbyId(context.lobbyId());
                response.setUserId(context.userId());
                response.setDisplayName(cache.getPlayerByUserId(context.userId()).getDisplayName());

                Card chosenCard = null;

                try {
                        chosenCard = cache.selectCard(context.userId(), request.chosenCardIndex());
                        if (chosenCard == null)
                                throw new UnableToChooseCardException(context.userId(), context.lobbyId());
                } catch (PlayerNotInLobbyException e) {
                        log.info("[WS RECEIVER] Player not in a lobby");

                        response.setEventType(WsEventType.ERROR_PLAYER_NOT_FOUND_IN_LOBBY);
                        response.setPayload(String.format("You are not in a lobby %d", context.userId(),
                                        context.lobbyId()));
                        senderService.sendPrivateMessageToTargetSet(targetIds, response);
                        throw e;
                } catch (PlayerDoesNotOwnThisCardException e) {
                        log.info("[WS RECEIVER] Player does not own this card");

                        response.setEventType(WsEventType.ERROR_PLAYER_DOESNT_OWN_THIS_CARD);
                        if (chosenCard != null)
                                response.setPayload(String.format("You do not own %s", chosenCard.getValue()));
                        else
                                response.setPayload("You do not own this card");
                        senderService.sendPrivateMessageToTargetSet(targetIds, response);
                        throw e;
                } catch (ChosenCardIndexIsOutOfBounds e) {
                        log.info("[WS RECEIVER] Chosen card index is out of bounds");

                        response.setEventType(WsEventType.ERROR_PLAYER_CHOSEN_CARD_INDEX_OUT_OF_BOUNDS);
                        response.setPayload(String.format("You can not choose the card with index in [0; 3], not %d",
                                        request.chosenCardIndex()));
                        senderService.sendPrivateMessageToTargetSet(targetIds, response);
                        throw e;
                } catch (UnableToChooseCardException e) {
                        log.info("[WS RECEIVER] Unable to choose a card");

                        response.setEventType(WsEventType.ERROR_PLAYER_UNABLE_TO_CHOOSE_CARD);
                        response.setPayload(String.format("You can not choose the card with index {}", context.userId(),
                                        request.chosenCardIndex()));
                        senderService.sendPrivateMessageToTargetSet(targetIds, response);
                        throw e;
                }
                response.setEventType(WsEventType.PLAYER_CHOSE_CARD);
                response.setPayload(String.format("Card %s chosen", chosenCard.getValue()));
                senderService.sendPrivateMessageToTargetSet(targetIds, response);
                lobbyCacheService.put(context.lobbyId(), cache);
                log.info(String.format("[WS RECEIVER] Player %s chose card ", context.userId()) +
                                chosenCard.getValue());
        }

        @MessageMapping("/lobby/fold")
        @SendToUser("/queue/private")
        public void fold(SimpMessageHeaderAccessor accessor, Principal principal) {

                WebSocketGameSessionContext context = sessionRegistry.getContext(accessor.getUser().getName());
                LobbyCache cache = lobbyCacheService.get(context.lobbyId());

                log.info("[WS RECEIVER] Folding cards (player {} from lobby {}, session {})",
                                context.userId(),
                                context.lobbyId(),
                                context.httpSessionId());

                Set<String> targetIds = sessionRegistry.getSessionsByLobbyId(context.lobbyId());
                Set<String> initiatorTargetIds = sessionRegistry.getSessionsByLobbyAndUser(context.lobbyId(),
                                context.userId());

                WsLobbyUserResponse<String> response = new WsLobbyUserResponse<String>();
                response.setLobbyId(context.lobbyId());
                response.setUserId(context.userId());

                if (cache == null) {
                        response.setEventType(WsEventType.ERROR_GAME_LOBBY_NOT_FOUND);
                        response.setPayload(String.format("Lobby with id %d was not found", context.lobbyId()));
                        senderService.sendPrivateMessageToTargetSet(targetIds, response);
                        throw new LobbyCacheNotFoundByIdException(context.lobbyId());
                }

                try {
                        cache.foldCards(context.userId());
                        lobbyCacheService.put(context.lobbyId(), cache);

                        response.setEventType(WsEventType.PLAYER_FOLDED_CARDS);
                        response.setDisplayName(cache.getPlayerByUserId(context.userId()).getDisplayName());
                        response.setPayload(String.format("Player %s folded cards",
                                        cache.getPlayerByUserId(context.userId()).getDisplayName()));

                        if (cache.getLobbyState() == LobbyState.LS_FIRST_FOLD_PROCESSED) {
                                taskManager.stopLobbyTask(context.lobbyId());
                                cache.setLobbyState(LobbyState.LS_WAITING_FOR_OTHER_FOLDS);
                                Set<String> lobbyTargetIds = sessionRegistry.getSessionsByLobbyId(cache.getLobbyId());
                                WsLobbyUserResponse<String> wsResponse = new WsLobbyUserResponse<String>();
                                wsResponse.setLobbyId(cache.getLobbyId());
                                wsResponse.setUserId(context.userId());
                                wsResponse.setDisplayName(cache.getPlayerByUserId(context.userId()).getDisplayName());
                                wsResponse.setEventType(WsEventType.GAME_FIRST_FOLD_PROCESSED);
                                wsResponse.setPayload(String.format("Player %s folded cards first", cache
                                                .getPlayerByUserId(cache.getFirstFoldedPlayerId()).getDisplayName()));
                                senderService.sendPrivateMessageToTargetSet(lobbyTargetIds, wsResponse);

                                gameService.scheduleAutoFoldCards(context.lobbyId());
                                senderService.sendPrivateMessageToTargetSet(targetIds, response);
                                lobbyCacheService.put(context.lobbyId(), cache);
                        }
                        if (cache.getFoldedPlayersAmount() == cache.getPlayers().size()) {
                                gameService.finishGame(cache.getLobbyId());
                                lobbyCacheService.remove(context.lobbyId());
                        }
                } catch (PlayerNotInLobbyException e) {
                        log.info("[WS RECEIVER] Player not in a lobby");

                        response.setEventType(WsEventType.ERROR_PLAYER_NOT_FOUND_IN_LOBBY);
                        response.setPayload(String.format("You are not in a lobby %d", context.userId(),
                                        context.lobbyId()));
                        lobbyCacheService.put(context.lobbyId(), cache);
                        senderService.sendPrivateMessageToTargetSet(initiatorTargetIds, response);
                        throw e;
                } catch (PlayerAlreadyFoldedException e) {
                        log.info("[WS RECEIVER] Player already folded");

                        response.setEventType(WsEventType.ERROR_PLAYER_ALREADY_FOLDED);
                        response.setPayload("You already folded cards");
                        lobbyCacheService.put(context.lobbyId(), cache);
                        senderService.sendPrivateMessageToTargetSet(initiatorTargetIds, response);
                        throw e;
                } catch (PlayerIllegalFoldException e) {
                        log.info("[WS RECEIVER] Player tried to fold illegally");

                        response.setEventType(WsEventType.ERROR_PLAYER_ILLEGAL_FOLD_ATTEMPT);
                        response.setPayload(String.format("-%d$, you rouge!", LobbyConstants.FINE_FOR_ILLEGAL_FOLD));
                        lobbyCacheService.put(context.lobbyId(), cache);
                        senderService.sendPrivateMessageToTargetSet(initiatorTargetIds, response);
                        throw e;
                } catch (CardsWereNotDealedException e) {
                        log.info("[WS RECEIVER] Cards were not dealed for this lobby yet");

                        response.setEventType(WsEventType.ERROR_GAME_CARDS_WERE_NOT_DEALED);
                        response.setPayload(String.format("Cards were not dealed for lobby %d yet", context.lobbyId()));
                        lobbyCacheService.put(context.lobbyId(), cache);
                        senderService.sendPrivateMessageToTargetSet(initiatorTargetIds, response);
                        throw e;
                }
        }
}
