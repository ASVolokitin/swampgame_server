package com.swampgame.game.exception;

public class WebSocketIllegalArgumentException extends IllegalArgumentException {

    public WebSocketIllegalArgumentException(String argumentName, String message) {
        super(String.format("Invalid websocket argument (%s): %s", argumentName, message));
    }
    
}
