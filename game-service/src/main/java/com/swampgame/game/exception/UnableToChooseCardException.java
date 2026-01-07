package com.swampgame.game.exception;

public class UnableToChooseCardException extends RuntimeException {

    public UnableToChooseCardException(Long userId, Long lobbyId) {
        super(String.format("Unable to choose card for user (id = ) from lobby %d", userId, lobbyId));
    }

    public UnableToChooseCardException(Long userId, Long lobbyId, String message) {
        super(message + String.format("(user with id = %d from lobby %d)", userId, lobbyId));
    }
    
}
