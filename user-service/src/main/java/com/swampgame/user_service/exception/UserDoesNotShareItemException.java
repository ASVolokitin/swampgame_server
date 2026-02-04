package com.swampgame.user_service.exception;

public class UserDoesNotShareItemException extends RuntimeException {

    public UserDoesNotShareItemException(Long userTelegramId, Long friendTelegramId, Long itemId) {
        super(String.format("User %d does not share item (id = %d) with a user %d", userTelegramId, itemId, friendTelegramId));
    }
    
}
