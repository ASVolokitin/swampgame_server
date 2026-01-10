package com.swampgame.game.service;

import com.swampgame.common.dto.user.request.IncreaseUserExpRequest;
import com.swampgame.common.dto.user.request.UpdateUserBalanceRequest;
import com.swampgame.game.api.dto.response.PlayerReceivedCardResponse;
import com.swampgame.game.api.dto.response.WsLobbyResponse;
import com.swampgame.game.api.dto.response.WsLobbyUserResponse;
import com.swampgame.game.api.dto.response.WsResponse;
import com.swampgame.game.component.LobbyTaskManager;
import com.swampgame.game.component.WebSocketSessionRegistry;
import com.swampgame.game.domain.LobbyConstants;
import com.swampgame.game.domain.model.Card;
import com.swampgame.game.domain.model.LeaderboardResult;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.domain.model.Player;
import com.swampgame.game.enums.CardRank;
import com.swampgame.game.enums.CardSuit;
import com.swampgame.game.enums.WsEventType;
import com.swampgame.game.exception.LobbyCacheNotFoundByIdException;
import com.swampgame.game.feign.IUserClient;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class GameService {

    private final LobbyCacheService lobbyCacheService;
    private final WebSocketSessionRegistry sessionRegistry;
    private final WSMessageSenderService senderService;
    private final IUserClient userClient;
    private final LobbyTaskManager taskManager;

    public boolean startGame(Long lobbyId) {
        dealCards(lobbyId);

        LobbyCache cache = lobbyCacheService.get(lobbyId);
        cache.setLobbyState(LobbyState.LS_GAME_IN_PROGRESS);
        lobbyCacheService.put(lobbyId, cache);

        WsLobbyResponse<String> response = new WsLobbyResponse<>();
        response.setLobbyId(cache.getLobbyId());
        response.setEventType(WsEventType.GAME_STARTED);
        response.setPayload("Game started");

        Set<String> targetIds = sessionRegistry.getSessionsByLobbyId(lobbyId);
        senderService.sendPrivateMessageToTargetSet(targetIds, response);

        for (Player player : cache.getPlayers()) {
            System.out.println(String.format("Player %s (id %d)", player.getDisplayName(), player.getUserId()));
            for (byte i = 0; i < 4; i++)
                System.out.println(player.getCard(i));
        }
        return false;
    }

    private void dealCards(Long lobbyId) {

        LobbyCache cache = lobbyCacheService.get(lobbyId);
        if (cache == null)
            throw new LobbyCacheNotFoundByIdException(lobbyId);

        List<Card> allCards = new ArrayList<>();

        for (int i = 0; i < cache.getPlayers().size(); i++) {
            for (CardSuit suit : CardSuit.values()) {
                allCards.add(new Card(suit, CardRank.values()[i]));
            }

        }

        Collections.shuffle(allCards);

        int cardsPerPlayer = 4;
        int currentCardIndex = 0;
        for (byte cardNumber = 0; cardNumber < cardsPerPlayer; cardNumber++) {
            for (Player player : cache.getPlayers()) {
                player.giveCard(allCards.get(currentCardIndex), cardNumber);
                currentCardIndex++;
            }
        }

        lobbyCacheService.put(lobbyId, cache);

    }

    public void swapCards(Long lobbyId) {

        LobbyCache cache = lobbyCacheService.get(lobbyId);
        if (cache == null) {
            throw new LobbyCacheNotFoundByIdException(lobbyId);
        }

        List<Player> players = cache.getPlayers();
        int playerCount = players.size();

        int[] selectedIndexes = new int[playerCount];
        for (int i = 0; i < playerCount; i++) {
            selectedIndexes[i] = players.get(i).getSelectedCardIndex();
        }

        Card[] rotatedCards = new Card[playerCount];
        for (int i = 0; i < playerCount; i++) {
            rotatedCards[i] = players.get(i).getHand()[selectedIndexes[i]];
        }

        for (int i = 0; i < playerCount; i++) {
            int fromIndex = (i == 0) ? playerCount - 1 : i - 1;
            players.get(i).getHand()[selectedIndexes[i]] = rotatedCards[fromIndex];
        }

        for (int i = 0; i < playerCount; i++) {
            Player player = players.get(i);
            Card receivedCard = player.getHand()[selectedIndexes[i]];

            log.info(
                    "[GAME] Player {} from lobby {} received {}",
                    player.getDisplayName(),
                    lobbyId,
                    receivedCard.getValue());

            Set<String> targetIds = sessionRegistry.getSessionsByLobbyAndUser(
                    lobbyId,
                    player.getUserId());

            WsLobbyUserResponse<PlayerReceivedCardResponse> response = new WsLobbyUserResponse<>();

            response.setEventType(WsEventType.PLAYER_RECIEVED_CARD);
            response.setDisplayName(player.getDisplayName());
            response.setLobbyId(lobbyId);
            response.setUserId(player.getUserId());

            PlayerReceivedCardResponse payload = new PlayerReceivedCardResponse();
            payload.setCard(receivedCard);
            payload.setMessage(
                    String.format(
                            "Player %s got card %s",
                            player.getDisplayName(),
                            receivedCard.getValue()));
            payload.setIdx((long) selectedIndexes[i]);

            response.setPayload(payload);

            senderService.sendPrivateMessageToTargetSet(targetIds, response);
        }

        for (Player player : players) {
            player.setSelectedCardIndex(0);
        }
        cache.setLastSwapTimestamp(Instant.now().toEpochMilli());
        lobbyCacheService.put(lobbyId, cache);
    }

    // public void foldCards(Long playerUserId) {
    // Player player = getPlayerByUserId(playerUserId);
    // if (player == null)
    // throw new PlayerNotInLobbyException(playerUserId);
    // else if (player.getFoldOrderNumber() != null)
    // throw new PlayerAlreadyFoldedException(playerUserId, lobbyId);

    // if (this.firstFoldedPlayerId == null) {
    // log.info("[GAME CACHE] First fold attempt in lobby {} by player {}", lobbyId,
    // playerUserId);
    // try {
    // if (!player.checkFoldAbility()) {
    // log.info("Current fine is {}", player.getMoneyTaken());
    // player.finePlayer(LobbyConstants.FINE_FOR_ILLEGAL_FOLD);
    // log.info("Current fine is {}", player.getMoneyTaken());
    // throw new PlayerIllegalFoldException(playerUserId, lobbyId);
    // }
    // this.firstFoldedPlayerId = player.getUserId();
    // this.lobbyState = LobbyState.LS_FIRST_FOLD_PROCESSED;
    // } catch (CardsWereNotDealedException e) {
    // throw e;
    // }
    // }
    // this.foldedPlayersAmount++;
    // player.setFoldOrderNumber(foldedPlayersAmount);
    // this.leaderboard.add(player.getDisplayName());
    // log.info("Player {} is folding under the number {}", playerUserId,
    // this.foldedPlayersAmount);

    // }

    // public void foldCards(Long lobbyId, Long userId) {
    // LobbyCache cache = lobbyCacheService.get(lobbyId);
    // if (cache == null)
    // throw new LobbyCacheNotFoundByIdException(lobbyId);

    // Player player = cache.getPlayerByUserId(userId);
    // if (player == null)
    // throw new PlayerNotInLobbyException(userId);
    // else if (player.getFoldOrderNumber() != null)
    // throw new PlayerAlreadyFoldedException(userId, lobbyId);

    // if (cache.getFirstFoldedPlayerId() == null) {
    // log.info("[GAME CACHE] First fold attempt in lobby {} by player {}", lobbyId,
    // userId);
    // try {
    // if (!player.checkFoldAbility()) {
    // log.info("Current fine is {}", player.getMoneyTaken());
    // player.finePlayer(LobbyConstants.FINE_FOR_ILLEGAL_FOLD);
    // log.info("Current fine is {}", player.getMoneyTaken());
    // lobbyCacheService.put(lobbyId, cache);
    // throw new PlayerIllegalFoldException(userId, lobbyId);
    // }
    // cache.setFirstFoldedPlayerId(player.getUserId());
    // cache.setLobbyState(LobbyState.LS_FIRST_FOLD_PROCESSED);
    // } catch (CardsWereNotDealedException e) {
    // throw e;
    // } finally {
    // lobbyCacheService.put(lobbyId, cache);
    // }
    // }
    // cache.setFoldedPlayersAmount(cache.getFoldedPlayersAmount() + 1);
    // player.setFoldOrderNumber(cache.getFoldedPlayersAmount());
    // cache.getLeaderboard().add(player.getDisplayName());

    // lobbyCacheService.put(lobbyId, cache);
    // log.info("Player {} folded under the number {}", player.getUserId(),
    // cache.getFoldedPlayersAmount());
    // }

    public void scheduleAutoFoldCards(Long lobbyId) {
        LobbyCache cache = lobbyCacheService.get(lobbyId);
        if (cache == null)
            throw new LobbyCacheNotFoundByIdException(lobbyId);

        for (Player player : cache.getPlayers()) {
            if (player.getFoldOrderNumber() == null) {
                Runnable task = () -> {
                    LobbyCache currentCache = lobbyCacheService.get(lobbyId);
                    if (currentCache == null) return;
                    Player currentPlayer = currentCache.getPlayerByUserId(player.getUserId());
                    if (currentPlayer.getFoldOrderNumber() == null) {
                        
                        currentCache.foldCards(player.getUserId());
                        lobbyCacheService.put(lobbyId, currentCache);
                        
                        WsLobbyUserResponse<String> response = new WsLobbyUserResponse<String>();
                        response.setLobbyId(lobbyId);
                        response.setUserId(player.getUserId());
                        response.setEventType(WsEventType.PLAYER_FOLDED_CARDS);
                        response.setDisplayName(player.getDisplayName());
                        response.setPayload(String.format("Cards folded"));  
                        senderService.sendPrivateMessageToTargetSet(sessionRegistry.getSessionsByLobbyId(lobbyId), response);
                        lobbyCacheService.put(lobbyId, currentCache);
                        if (cache.getFoldedPlayersAmount() == cache.getPlayers().size()) {
                                finishGame(currentCache.getLobbyId());
                                lobbyCacheService.remove(lobbyId);
                        }
                        lobbyCacheService.put(lobbyId, currentCache);
                        log.info("[GAME] Cards of player {} were folded automatically", player.getDisplayName());

                        if (currentCache.getFoldedPlayersAmount() == currentCache.getPlayers().size()) {
                                finishGame(currentCache.getLobbyId());
                        }
                        // lobbyCacheService.put(lobbyId, currentCache);
                        
                    }
                };
                taskManager.scheduleOneTimeLobbyTask(lobbyId, task, LobbyConstants.AUTO_FOLD_TIMEOUT);
            }
        }

    }

    public void finishGame(Long lobbyId) {
        LobbyCache cache = lobbyCacheService.get(lobbyId);
        if (cache == null)
            throw new LobbyCacheNotFoundByIdException(lobbyId);

        cache.setLobbyState(LobbyState.LS_GAME_ENDED);
        lobbyCacheService.put(lobbyId, cache);

        WsResponse<ArrayList<LeaderboardResult>> response = new WsResponse<>();
        response.setEventType(WsEventType.GAME_FINISHED);

        ArrayList<LeaderboardResult> leaderboard = new ArrayList<>();

        for (Player player : cache.getPlayers()) {
            int reward = LobbyConstants.REWARD_FOR_DEFEATING_ONE_PLAYER
                    * (cache.getPlayers().size() - player.getFoldOrderNumber() + 1);
            player.setMoneyEarned(reward);
            log.info("Player {} earned {}$ for playing a game in lobby {}", player.getDisplayName(),
                    player.getMoneyEarned(), lobbyId);
            Long totalEarned = Long.valueOf(player.getMoneyEarned() - player.getMoneyTaken());
            UpdateUserBalanceRequest request = new UpdateUserBalanceRequest(player.getUserId(), totalEarned);
            userClient.updateBalance(request);
            IncreaseUserExpRequest expRequest = new IncreaseUserExpRequest(player.getUserId(), (totalEarned).intValue());
            userClient.addExp(expRequest);

            LeaderboardResult leaderboardResult = new LeaderboardResult();
            leaderboardResult.setUserId(player.getUserId());
            leaderboardResult.setDisplayName(player.getDisplayName());
            leaderboardResult.setPlace(player.getFoldOrderNumber());
            leaderboardResult.setMoneyEarned(reward);
            leaderboardResult.setExpEarned(reward);

            leaderboard.add(leaderboardResult);
        }
        lobbyCacheService.remove(lobbyId);
        taskManager.stopLobbyTask(lobbyId);

        response.setPayload(leaderboard);
        Set<String> targetIds = sessionRegistry.getSessionsByLobbyId(lobbyId);
        senderService.sendPrivateMessageToTargetSet(targetIds, response);

        log.info("Game ended in lobby {}", lobbyId);
    }

    // public Map<Long, Integer> getBoostsMapByUserId(Long userId) {
    //     Map<Long, Integer> userBoostsMap = userClient.getAllItemsMap(userId).getBody();
    //     if (userBoostsMap == null) {
    //         log.info("[GAME] Unable to get boosts for user (id = {})", userId);
    //        throw new UnableToGetBoostsByUserIdException(userId);
    //     }

    //    return userBoostsMap;
    //}

}
