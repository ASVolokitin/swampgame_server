package com.swampgame.user_service.exception;

import com.swampgame.common.exception.ResourceNotFoundException;

import static com.swampgame.common.exception.ExceptionMessageBuilder.resourceNotFoundExceptionMessage;

public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException(String message) {
        super(message);
    }

    public UserNotFoundException(Long id) {
        super(resourceNotFoundExceptionMessage("User", id));
    }
    
}
