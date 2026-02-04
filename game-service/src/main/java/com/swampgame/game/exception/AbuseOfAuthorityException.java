package com.swampgame.game.exception;

public class AbuseOfAuthorityException extends RuntimeException {

    public AbuseOfAuthorityException() {
        super("Abuse of authority detected");
    }

    public AbuseOfAuthorityException(String message) {
        super(message);
    }
    
}
