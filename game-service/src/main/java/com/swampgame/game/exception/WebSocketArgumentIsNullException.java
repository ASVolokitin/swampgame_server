package com.swampgame.game.exception;

public class WebSocketArgumentIsNullException extends WebSocketIllegalArgumentException {

    public WebSocketArgumentIsNullException(String argumentName) {
        super(argumentName, "argument is null");
    }
    
}
