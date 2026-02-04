package com.swampgame.game.exception;

public class WebSocketTokenIsNullException extends WebSocketArgumentIsNullException {

    public WebSocketTokenIsNullException() {
        super("token");
    }
    
}
