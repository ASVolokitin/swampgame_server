package com.swampgame.game.exception;

import com.swampgame.common.exception.ResourceNotFoundByIdException;

public class LobbyCacheNotFoundByIdException extends ResourceNotFoundByIdException {

    public LobbyCacheNotFoundByIdException(Number id) {
        super(id, String.format("Lobby cache not found with id %s", id));
    }
    
}

