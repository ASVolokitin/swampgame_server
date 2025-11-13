package com.swampgame.user_service.exception;

import com.swampgame.common.exception.ResourceNotFoundByIdException;

public class UserNotFoundByTelegramIdException extends ResourceNotFoundByIdException {

    public UserNotFoundByTelegramIdException(Number id) {
        super(id, String.format("User not found with telegram id %s", id));
    }
    
}
