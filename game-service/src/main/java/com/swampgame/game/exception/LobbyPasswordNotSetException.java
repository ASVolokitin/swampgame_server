package com.swampgame.game.exception;

public class LobbyPasswordNotSetException extends RuntimeException {

    public LobbyPasswordNotSetException(Long lobbyId) {
        super("Lobby " + lobbyId + " does not have a password configured.");
    }
}