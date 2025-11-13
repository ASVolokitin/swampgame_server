package com.swampgame.user_service.exception;

public class FriendshipAlreadyExistsException extends RuntimeException {
    public FriendshipAlreadyExistsException(Long requesterId, Long addresseeId) {
        super("Friendship between " + requesterId + " and " + addresseeId + " already exists");
    }
}