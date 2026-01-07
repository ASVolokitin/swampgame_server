package com.swampgame.game.service;

import com.swampgame.common.dto.user.request.UpdateUserBalanceRequest;
import com.swampgame.game.component.WebSocketSessionRegistry;
import com.swampgame.game.domain.LobbyConstants;
import com.swampgame.game.domain.model.Card;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.domain.model.Player;
import com.swampgame.game.enums.CardRank;
import com.swampgame.game.enums.CardSuit;
import com.swampgame.game.exception.CardsWereNotDealedException;
import com.swampgame.game.exception.LobbyCacheNotFoundByIdException;
import com.swampgame.game.exception.PlayerAlreadyFoldedException;
import com.swampgame.game.exception.PlayerIllegalFoldException;
import com.swampgame.game.exception.PlayerNotInLobbyException;
import com.swampgame.game.feign.IUserClient;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class GameService {

    private final LobbyCacheService lobbyCacheService;
    private final WebSocketSessionRegistry sessionRegistry;
    private final WSMessageSenderService senderService;
    private final IUserClient userClient;

    public boolean startGame(Long lobbyId) {
        dealCards(lobbyId);

        LobbyCache cache = lobbyCacheService.get(lobbyId);
        cache.setLobbyState(LobbyState.LS_CHOOSING_CARD);
        lobbyCacheService.put(lobbyId, cache);
        for (Player player : cache.getPlayers()) {
            System.out.println(String.format("Player %s (id %d)", player.getDisplayName(), player.getUserId()));
            for (byte i = 0; i < 4; i++)
                System.out.println(player.getCard(i));
        }
        return false;
    }

    public boolean finishGame() {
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
        if (cache == null)
            throw new LobbyCacheNotFoundByIdException(lobbyId);
        cache.swapCards();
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
    //     LobbyCache cache = lobbyCacheService.get(lobbyId);
    //     if (cache == null)
    //         throw new LobbyCacheNotFoundByIdException(lobbyId);

    //     Player player = cache.getPlayerByUserId(userId);
    //     if (player == null)
    //         throw new PlayerNotInLobbyException(userId);
    //     else if (player.getFoldOrderNumber() != null)
    //         throw new PlayerAlreadyFoldedException(userId, lobbyId);

    //     if (cache.getFirstFoldedPlayerId() == null) {
    //         log.info("[GAME CACHE] First fold attempt in lobby {} by player {}", lobbyId, userId);
    //         try {
    //             if (!player.checkFoldAbility()) {
    //                 log.info("Current fine is {}", player.getMoneyTaken());
    //                 player.finePlayer(LobbyConstants.FINE_FOR_ILLEGAL_FOLD);
    //                 log.info("Current fine is {}", player.getMoneyTaken());
    //                 lobbyCacheService.put(lobbyId, cache);
    //                 throw new PlayerIllegalFoldException(userId, lobbyId);
    //             }
    //             cache.setFirstFoldedPlayerId(player.getUserId());
    //             cache.setLobbyState(LobbyState.LS_FIRST_FOLD_PROCESSED);
    //         } catch (CardsWereNotDealedException e) {
    //             throw e;
    //         } finally {
    //             lobbyCacheService.put(lobbyId, cache);
    //         }
    //     }
    //     cache.setFoldedPlayersAmount(cache.getFoldedPlayersAmount() + 1);
    //     player.setFoldOrderNumber(cache.getFoldedPlayersAmount());
    //     cache.getLeaderboard().add(player.getDisplayName());

    //     lobbyCacheService.put(lobbyId, cache);
    //     log.info("Player {} folded under the number {}", player.getUserId(), cache.getFoldedPlayersAmount());
    // }

    public void finishGame(Long lobbyId) {
        LobbyCache cache = lobbyCacheService.get(lobbyId);
        if (cache == null)
            throw new LobbyCacheNotFoundByIdException(lobbyId);

        for (Player player : cache.getPlayers()) {
            int reward = LobbyConstants.REWARD_FOR_DEFEATING_ONE_PLAYER
                    * (cache.getPlayers().size() - player.getFoldOrderNumber() + 1);
            player.setMoneyEarned(reward);
            log.info("Player {} earned {}$ for playing a game in lobby {}", player.getDisplayName(),
                    player.getMoneyEarned(), lobbyId);
            Long totalEarned = Long.valueOf(player.getMoneyEarned() - player.getMoneyTaken());
            UpdateUserBalanceRequest request = new UpdateUserBalanceRequest(player.getUserId(), totalEarned);
            userClient.updateBalance(request);
        }
        cache.setLobbyState(LobbyState.LS_GAME_ENDED);
        lobbyCacheService.put(lobbyId, cache);

        Set<String> targetIds = sessionRegistry.getSessionsByLobbyId(lobbyId);
        senderService.sendPrivateMessageToTargetSet(targetIds, cache.getLeaderboard().toString());
        log.info("Game ended in lobby {}", lobbyId);
    }

}
