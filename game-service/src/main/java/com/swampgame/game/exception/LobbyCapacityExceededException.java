package com.swampgame.game.exception;

public class LobbyCapacityExceededException extends RuntimeException {
    public LobbyCapacityExceededException(Long lobbyId, int capacity) {
        super(String.format("Lobby %d is full (capacity %d)", lobbyId, capacity));
    }
}