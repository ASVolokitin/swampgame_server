package com.swampgame.game.domain.model;

import com.swampgame.game.domain.LobbyConstants;
import com.swampgame.game.exception.LobbyCapacityExceededException;
import com.swampgame.game.exception.PlayerAlreadyInLobbyException;
import com.swampgame.game.exception.PlayerNotInLobbyException;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyEvent;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyState;
import lombok.Getter;
import lombok.Setter;
import org.springframework.statemachine.StateMachine;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class LobbyCache {
    private final Long lobbyId;
    private final Set<Long> playerIds;
    // private final StateMachine<LobbyState, LobbyEvent> lobbyStateMachine;
    private LobbyState lobbyState;
    
    private Long initGameStartTimestamp;
    private Long lastMoveTimestamp;

    public LobbyCache(Long lobbyId, StateMachine<LobbyState, LobbyEvent> lobbyStateMachine) {
        this.lobbyId = lobbyId;
        this.playerIds = new HashSet<>();
        // this.lobbyStateMachine = lobbyStateMachine;
    }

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
