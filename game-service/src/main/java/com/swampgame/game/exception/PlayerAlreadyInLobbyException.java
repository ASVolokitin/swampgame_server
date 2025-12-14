package com.swampgame.game.exception;

public class PlayerAlreadyInLobbyException extends RuntimeException {
    public PlayerAlreadyInLobbyException(Long userId, Long lobbyId) {
        super(String.format("User %d is already in lobby %d", userId, lobbyId));
    }
}