package com.swampgame.user_service.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class FriendshipId {

    private Long requesterId;
    private Long addresseeId;

    public FriendshipId() {}

    public FriendshipId(Long requesterId, Long addresseeId) {
        this.requesterId = requesterId;
        this.addresseeId = addresseeId;
    }
}