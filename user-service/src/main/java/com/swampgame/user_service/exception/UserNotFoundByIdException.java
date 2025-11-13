package com.swampgame.user_service.exception;

import com.swampgame.common.exception.ResourceNotFoundByIdException;

public class UserNotFoundByIdException extends ResourceNotFoundByIdException {

    public UserNotFoundByIdException(Number id) {
        super(id, String.format("User not found with id %s", id));
    }
    
}

