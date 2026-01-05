package com.swampgame.game.exception;

public class WebSocketLobbyIdIsNullException extends WebSocketArgumentIsNullException {

    public WebSocketLobbyIdIsNullException() {
        super("lobby ID");
    }
    
}
