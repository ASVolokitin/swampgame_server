package com.swampgame.game.service;

import com.swampgame.game.api.dto.request.ChooseCardRequest;
import com.swampgame.game.component.WebSocketSessionRegistry;
import com.swampgame.game.domain.LobbyConstants;
import com.swampgame.game.domain.model.Card;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.domain.model.WebSocketSessionContext;
import com.swampgame.game.exception.CardsWereNotDealedException;
import com.swampgame.game.exception.ChosenCardIndexIsOutOfBounds;
import com.swampgame.game.exception.LobbyCacheNotFoundByIdException;
import com.swampgame.game.exception.PlayerAlreadyFoldedException;
import com.swampgame.game.exception.PlayerDoesNotOwnThisCardException;
import com.swampgame.game.exception.PlayerIllegalFoldException;
import com.swampgame.game.exception.PlayerNotInLobbyException;
import com.swampgame.game.exception.UnableToChooseCardException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Set;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WSMessageProcessorService {

        private final LobbyCacheService lobbyCacheService;
        private final GameService gameService;
        private final WSMessageSenderService senderService;
        private final WebSocketSessionRegistry sessionRegistry;

        @MessageMapping("/lobby/selectCard")
        @SendToUser("/queue/private")
        public void processChosenCard(
                        @Payload ChooseCardRequest request,
                        SimpMessageHeaderAccessor accessor,
                        Principal principal) {

                WebSocketSessionContext context = sessionRegistry.getContext(accessor.getUser().getName());
                LobbyCache cache = lobbyCacheService.get(context.lobbyId());

                log.info("[WS RECEIVER] Choosing card (player {} from lobby {}, session {})",
                                context.userId(),
                                context.lobbyId(),
                                context.httpSessionId());

                Set<String> targetIds = sessionRegistry.getSessionsByLobbyAndUser(context.lobbyId(), context.userId());

                if (cache == null) {
                        senderService.sendPrivateMessageToTargetSet(targetIds,
                                        String.format("Lobby with id %d was not found", context.lobbyId()));
                        throw new LobbyCacheNotFoundByIdException(context.lobbyId());
                }

                Card chosenCard = null;

                try {
                        chosenCard = cache.selectCard(context.userId(), request.chosenCardIndex());
                        if (chosenCard == null)
                                throw new UnableToChooseCardException(context.userId(), context.lobbyId());
                } catch (PlayerNotInLobbyException e) {
                        log.info("[WS RECEIVER] Player not in a lobby");
                        senderService.sendPrivateMessageToTargetSet(targetIds,
                                        String.format("Player %d is not in a lobby %d", context.userId(),
                                                        context.lobbyId()));
                        throw e;
                } catch (PlayerDoesNotOwnThisCardException e) {
                        log.info("[WS RECEIVER] Player does not own this card");
                        senderService.sendPrivateMessageToTargetSet(targetIds,
                                        String.format("Player %d does not own the card %s", context.userId(),
                                                        chosenCard.getValue()));
                        throw e;
                } catch (ChosenCardIndexIsOutOfBounds e) {
                        log.info("[WS RECEIVER] Chosen card index is out of bounds");
                        senderService.sendPrivateMessageToTargetSet(targetIds,
                                        String.format("You can not choose the card with index in [0; 3], not %d",
                                                        request.chosenCardIndex()));
                        throw e;
                } catch (UnableToChooseCardException e) {
                        log.info("[WS RECEIVER] Unable to choose a card");
                        senderService.sendPrivateMessageToTargetSet(targetIds,
                                        String.format("You can not choose the card with index {}", context.userId(),
                                                        request.chosenCardIndex()));
                        throw e;
                }

                senderService.sendPrivateMessageToTargetSet(targetIds,
                                String.format("Card %s chosen", chosenCard.getValue()));
                lobbyCacheService.put(context.lobbyId(), cache);
                log.info(String.format("[WS RECEIVER] Player %s chose card ", context.userId()) +
                                chosenCard.getValue());
        }

        @MessageMapping("/lobby/fold")
        @SendToUser("/queue/private")
        public void fold(SimpMessageHeaderAccessor accessor, Principal principal) {

                WebSocketSessionContext context = sessionRegistry.getContext(accessor.getUser().getName());
                LobbyCache cache = lobbyCacheService.get(context.lobbyId());

                log.info("[WS RECEIVER] Folding cards (player {} from lobby {}, session {})",
                                context.userId(),
                                context.lobbyId(),
                                context.httpSessionId());

                Set<String> targetIds = sessionRegistry.getSessionsByLobbyAndUser(context.lobbyId(), context.userId());

                if (cache == null) {
                        senderService.sendPrivateMessageToTargetSet(targetIds,
                                        String.format("Lobby with id %d was not found", context.lobbyId()));
                        throw new LobbyCacheNotFoundByIdException(context.lobbyId());
                }

                try {
                        // gameService.foldCards(context.lobbyId(), context.userId());
                        cache.foldCards(context.userId());
                        lobbyCacheService.put(context.lobbyId(), cache);
                        senderService.sendPrivateMessageToTargetSet(targetIds, "Cards folded successfully");
                        if (cache.getFoldedPlayersAmount() == cache.getPlayers().size()) {
                                gameService.finishGame(cache.getLobbyId());
                        }
                } catch (PlayerNotInLobbyException e) {
                        log.info("[WS RECEIVER] Player not in a lobby");
                        senderService.sendPrivateMessageToTargetSet(targetIds,
                                        String.format("Player %d is not in a lobby %d", context.userId(),
                                                        context.lobbyId()));
                        throw e;
                } catch (PlayerAlreadyFoldedException e) {
                        log.info("[WS RECEIVER] Player already folded");
                        senderService.sendPrivateMessageToTargetSet(targetIds, e.getMessage());
                        throw e;
                } catch (PlayerIllegalFoldException e) {
                        log.info("[WS RECEIVER] Player tried to fold illegally");
                        senderService.sendPrivateMessageToTargetSet(targetIds,
                                        String.format("-%d$, you rouge!", LobbyConstants.FINE_FOR_ILLEGAL_FOLD));
                        throw e;
                } catch (CardsWereNotDealedException e) {
                        log.info("[WS RECEIVER] Cards were not dealed for this lobby yet");
                        senderService.sendPrivateMessageToTargetSet(targetIds, e.getMessage());
                        throw e;
                } finally {
                        lobbyCacheService.put(context.lobbyId(), cache);
                }
        }
}
