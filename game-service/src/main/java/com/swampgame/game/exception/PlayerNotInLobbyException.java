package com.swampgame.game.exception;

public class PlayerNotInLobbyException extends RuntimeException {
    public PlayerNotInLobbyException(Long userId, Long lobbyId) {
        super(String.format("User %d is not in lobby %d", userId, lobbyId));
    }

    public PlayerNotInLobbyException(Long userId) {
        super(String.format("User %d is not in a lobby", userId));
    }
}