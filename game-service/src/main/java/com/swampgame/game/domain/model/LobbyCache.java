package com.swampgame.game.domain.model;

import com.swampgame.game.domain.LobbyConstants;
import com.swampgame.game.exception.CardsWereNotDealedException;
import com.swampgame.game.exception.LobbyCapacityExceededException;
import com.swampgame.game.exception.PlayerAlreadyFoldedException;
import com.swampgame.game.exception.PlayerAlreadyInLobbyException;
import com.swampgame.game.exception.PlayerDoesNotOwnThisCardException;
import com.swampgame.game.exception.PlayerIllegalFoldException;
import com.swampgame.game.exception.PlayerNotInLobbyException;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyState;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;

@Getter
@Setter
@Slf4j
public class LobbyCache implements Serializable {
    private Long lobbyId;
    private Long hostUserId;
    private Long firstFoldedPlayerId;
    private int foldedPlayersAmount;
    private ArrayList<Player> players;
    private ArrayList<String> leaderboard;
    private byte capacity;
    private LobbyState lobbyState;

    private Long initGameStartTimestamp;
    private Long lastMoveTimestamp;

    public LobbyCache(Long lobbyId, Long hostUserId, byte capacity) {
        this.lobbyId = lobbyId;
        this.hostUserId = hostUserId;
        this.firstFoldedPlayerId = null;
        this.foldedPlayersAmount = 0;
        this.players = new ArrayList<>();
        this.leaderboard = new ArrayList<>();
        this.capacity = capacity;
        this.lobbyState = LobbyState.LS_WAITING_FOR_PLAYERS;
    }

    public boolean addPlayer(Player player) {
        if (players.size() >= LobbyConstants.MAX_CAPACITY) {
            throw new LobbyCapacityExceededException(lobbyId, capacity);
        }
        if (!players.add(player)) {
            throw new PlayerAlreadyInLobbyException(player.getUserId(), lobbyId);
        }
        return true;
    }

    public boolean removePlayer(Long userId) {
        if (userId == null || players == null) {
            return false;
        }

        Iterator<Player> iterator = players.iterator();
        while (iterator.hasNext()) {
            Player player = iterator.next();
            if (player != null && userId.equals(player.getUserId())) {
                iterator.remove();
                return true;
            }
        }

        throw new PlayerNotInLobbyException(userId);
    }

    public boolean containsPlayer(Long userId) {
        if (getPlayerByUserId(userId) != null)
            return true;
        return false;
    }

    public Player getPlayerByUserId(Long userId) {
        if (userId == null || players == null || players.isEmpty()) {
            return null;
        }

        for (Player player : players) {
            if (player != null && userId.equals(player.getUserId())) {
                return player;
            }
        }

        return null;
    }

    public void selectCard(Long userId, Card chosenCard) {

        for (Player player : players) {
            if (player != null && userId.equals(player.getUserId())) {

                System.out.println(player);
                for (int i = 0; i < player.getHand().length; i++) {
                    if (player.getHand()[i].equals(chosenCard)) {
                        player.setSelectedCardIndex(i);
                        log.info("[LOBBY CACHE] Player (id = {}) chose card {}",
                                player.getDisplayName(),
                                player.getHand()[player.getSelectedCardIndex()].getValue());
                        return;
                    }
                }
                log.info("Card not found in inventory");

                throw new PlayerDoesNotOwnThisCardException(userId, chosenCard);

            }
        }
        throw new PlayerNotInLobbyException(userId, lobbyId);
    }

    public void swapCards() {

        Card cardOfLastPlayer = players.get(players.size() - 1)
                .getHand()[players.get(players.size() - 1).getSelectedCardIndex()];

        for (int i = players.size() - 1; i > 0; i--) {
            players.get(i).getHand()[players.get(i).getSelectedCardIndex()] = players.get(i - 1)
                    .getHand()[players.get(i - 1).getSelectedCardIndex()];
            log.info("[LOBBY CACHE] Player {} from lobby {} got {} from player {}", players.get(i).getDisplayName(),
                    lobbyId, players.get(i).getHand()[players.get(i).getSelectedCardIndex()].getValue(),
                    players.get(i - 1).getDisplayName());
            players.get(i).setSelectedCardIndex(0);
        }

        players.get(0).getHand()[players.get(0).getSelectedCardIndex()] = cardOfLastPlayer;
        log.info("[LOBBY CACHE] Player {} from lobby {} got {} from player {}",
                players.get(0).getDisplayName(),
                lobbyId, players.get(0).getHand()[players.get(0).getSelectedCardIndex()],
                players.get(players.size() - 1).getDisplayName());
        players.get(0).setSelectedCardIndex(0);
    }

    public void foldCards(Long playerUserId) {
        Player player = getPlayerByUserId(playerUserId);
        if (player == null)
            throw new PlayerNotInLobbyException(playerUserId);
        else if (player.getFoldOrderNumber() != null)
            throw new PlayerAlreadyFoldedException(playerUserId, lobbyId);

        if (this.firstFoldedPlayerId == null) {
            log.info("[GAME CACHE] First fold attempt in lobby {} by player {}", lobbyId, playerUserId);
            try {
                if (!player.checkFoldAbility()) {
                    log.info("Current fine is {}", player.getMoneyTaken());
                    player.finePlayer(LobbyConstants.FINE_FOR_ILLEGAL_FOLD);
                    log.info("Current fine is {}", player.getMoneyTaken());
                    throw new PlayerIllegalFoldException(playerUserId, lobbyId);
                }
                this.firstFoldedPlayerId = player.getUserId();
                this.lobbyState = LobbyState.LS_FIRST_FOLD_PROCESSED;
            } catch (CardsWereNotDealedException e) {
                throw e;
            }
        }
        this.foldedPlayersAmount++;
        player.setFoldOrderNumber(foldedPlayersAmount);
        this.leaderboard.add(player.getDisplayName());
        log.info("Player {} is folding under the number {}", playerUserId, player.getFoldOrderNumber());

    }
}
