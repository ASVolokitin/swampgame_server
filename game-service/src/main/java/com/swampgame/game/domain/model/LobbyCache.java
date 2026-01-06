package com.swampgame.game.domain.model;

import com.swampgame.game.domain.LobbyConstants;
import com.swampgame.game.exception.LobbyCapacityExceededException;
import com.swampgame.game.exception.PlayerDoesNotOwnThisCardException;
import com.swampgame.game.exception.PlayerNotInLobbyException;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyState;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.LinkedHashMap;

@Getter
@Setter
@Slf4j
public class LobbyCache implements Serializable {
    private Long lobbyId;
    private Long hostUserId;
    private LinkedHashMap<Long, Player> players;
    private byte capacity;
    private LobbyState lobbyState;

    private Long initGameStartTimestamp;
    private Long lastMoveTimestamp;

    public LobbyCache(Long lobbyId, Long hostUserId, byte capacity) {
        this.lobbyId = lobbyId;
        this.hostUserId = hostUserId;
        this.players = new LinkedHashMap<>();
        this.capacity = capacity;
        this.lobbyState = LobbyState.LS_WAITING_FOR_PLAYERS;
    }

    public boolean addPlayer(Player player) {
        if (players.size() >= LobbyConstants.MAX_CAPACITY) {
            throw new LobbyCapacityExceededException(lobbyId, capacity);
        }
        players.put(player.getUserId(), player);
        return true;
    }

    public boolean removePlayer(Long userId) {
        if (userId == null || players == null) {
            return false;
        }

        if (players.remove(userId) == null)
            throw new PlayerNotInLobbyException(userId, lobbyId);

        return true;
    }

    public boolean containsPlayer(Long userId) {
        return players.containsKey(userId);
    }

    public void selectCard(Long userId, Card chosenCard) {

        Player player = players.get(userId);
        if (player == null)
            throw new PlayerNotInLobbyException(userId);

        for (Card currentCard : player.getHand()) {

            System.out.println("Current card: " + currentCard);
            if (chosenCard.equals(currentCard)) {
                System.out.println("== Chosen card: " + chosenCard);
                player.setSelectedCard(chosenCard);
                System.out.println(currentCard);
                return;
            }
        }
        log.info("Card not found in inventory");

        throw new PlayerDoesNotOwnThisCardException(userId, chosenCard);
    }
}
