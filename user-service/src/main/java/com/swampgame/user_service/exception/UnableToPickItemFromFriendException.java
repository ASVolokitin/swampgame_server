package com.swampgame.user_service.exception;

public class UnableToPickItemFromFriendException extends RuntimeException {

    public UnableToPickItemFromFriendException(Long itemId, Long friendTelegramId) {
        super(String.format("Unable to pick item (id = %d) from friend %d", itemId, friendTelegramId));
    }
    
}
