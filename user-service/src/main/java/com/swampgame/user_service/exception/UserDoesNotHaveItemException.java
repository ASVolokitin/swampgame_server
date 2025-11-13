package com.swampgame.user_service.exception;

public class UserDoesNotHaveItemException extends RuntimeException {

    public UserDoesNotHaveItemException(Long telegramUserId, Long itemId) {
        super(String.format("User %d does not have item with id %d", telegramUserId, itemId));
    }
    
}
