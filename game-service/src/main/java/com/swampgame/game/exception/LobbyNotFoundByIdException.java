package com.swampgame.game.exception;

import com.swampgame.common.exception.ResourceNotFoundByIdException;

public class LobbyNotFoundByIdException extends ResourceNotFoundByIdException {

    public LobbyNotFoundByIdException(Number id) {
        super(id, String.format("Lobby not found with id %s", id));
    }
    
}

