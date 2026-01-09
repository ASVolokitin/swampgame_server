package com.swampgame.game.domain.model;

import com.swampgame.game.domain.LobbyConstants;
import com.swampgame.game.exception.CardsWereNotDealedException;
import com.swampgame.game.exception.ChosenCardIndexIsOutOfBounds;
import com.swampgame.game.exception.LobbyCapacityExceededException;
import com.swampgame.game.exception.PlayerAlreadyFoldedException;
import com.swampgame.game.exception.PlayerAlreadyInLobbyException;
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

    public Card selectCard(Long userId, int chosenCardIndex) {

        if (chosenCardIndex < 0 || chosenCardIndex > 3)
            throw new ChosenCardIndexIsOutOfBounds(userId, userId, chosenCardIndex);

        for (Player player : players) {
            if (player != null && userId.equals(player.getUserId())) {

                player.setSelectedCardIndex(chosenCardIndex);
                log.info("[LOBBY CACHE] Player (id = {}) chose card {}",
                        player.getDisplayName(),
                        player.getHand()[player.getSelectedCardIndex()].getValue());
                return player.getHand()[player.getSelectedCardIndex()];
            }
        }
        throw new PlayerNotInLobbyException(userId, lobbyId);
    }

    public void swapCards() {

        // Collect only active (not folded) players
        ArrayList<Player> activePlayers = new ArrayList<>();
        for (Player player : players) {
            if (player != null && player.getFoldOrderNumber() == null) {
                activePlayers.add(player);
            }
        }

        // Nothing to swap
        if (activePlayers.size() < 2) {
            log.info("[LOBBY CACHE] Swap skipped — not enough active players");
            return;
        }

        // Store last active player's selected card
        Player lastPlayer = activePlayers.get(activePlayers.size() - 1);
        int lastIndex = lastPlayer.getSelectedCardIndex();
        Card lastCard = lastPlayer.getHand()[lastIndex];

        // Shift cards backwards
        for (int i = activePlayers.size() - 1; i > 0; i--) {
            Player current = activePlayers.get(i);
            Player previous = activePlayers.get(i - 1);

            int currentIndex = current.getSelectedCardIndex();
            int previousIndex = previous.getSelectedCardIndex();

            current.getHand()[currentIndex] = previous.getHand()[previousIndex];

            log.info("[LOBBY CACHE] Player {} from lobby {} got {} from player {}",
                    current.getDisplayName(),
                    lobbyId,
                    current.getHand()[currentIndex].getValue(),
                    previous.getDisplayName());

            current.setSelectedCardIndex(0);
        }

        // Put last card into first active player
        Player firstPlayer = activePlayers.get(0);
        int firstIndex = firstPlayer.getSelectedCardIndex();
        firstPlayer.getHand()[firstIndex] = lastCard;

        log.info("[LOBBY CACHE] Player {} from lobby {} got {} from player {}",
                firstPlayer.getDisplayName(),
                lobbyId,
                lastCard.getValue(),
                lastPlayer.getDisplayName());

        firstPlayer.setSelectedCardIndex(0);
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
