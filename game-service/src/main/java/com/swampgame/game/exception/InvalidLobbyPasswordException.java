package com.swampgame.game.exception;

public class InvalidLobbyPasswordException extends RuntimeException {

    public InvalidLobbyPasswordException() {
        super("Provided lobby password is invalid.");
    }
}