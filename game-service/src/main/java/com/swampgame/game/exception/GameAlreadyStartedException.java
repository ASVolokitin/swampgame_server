package com.swampgame.game.exception;

public class GameAlreadyStartedException extends RuntimeException {

    public GameAlreadyStartedException(Long lobbyId) {
        super(String.format("Game already started in a lobby %d", lobbyId));
    }
    
}
