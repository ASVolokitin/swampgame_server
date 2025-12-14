package com.swampgame.game.domain.entity;

import com.swampgame.game.domain.LobbyConstants;
import com.swampgame.game.exception.LobbyCapacityExceededException;
import com.swampgame.game.exception.PlayerAlreadyInLobbyException;
import com.swampgame.game.exception.PlayerNotInLobbyException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Set;

@Getter
@AllArgsConstructor
public class LobbyCache {
    private final Long lobbyId;
    private final Set<Long> playerIds;

    public boolean addPlayer(Long userId, int capacity) {
        if (playerIds.size() >= LobbyConstants.MAX_CAPACITY) {
            throw new LobbyCapacityExceededException(lobbyId, capacity);
        }
        if (!playerIds.add(userId)) {
            throw new PlayerAlreadyInLobbyException(userId, lobbyId);
        }
        return true;
    }

    public void removePlayer(Long userId) {
        if (!playerIds.remove(userId)) {
            throw new PlayerNotInLobbyException(userId, lobbyId);
        }
    }
}
