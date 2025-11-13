package com.swampgame.user_service.exception;

public class FriendshipDoesNotExistException extends RuntimeException {
    public FriendshipDoesNotExistException(Long requesterId, Long addresseeId) {
        super("Friendship between " + requesterId + " and " + addresseeId + " does not exist");
    }
}