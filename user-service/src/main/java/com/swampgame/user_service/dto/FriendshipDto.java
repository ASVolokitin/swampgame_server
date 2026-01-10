package com.swampgame.user_service.dto;

import java.time.Instant;

public record FriendshipDto(
        Long requesterUserId,
        Long addresseeUserId,
        String status,
        Instant createdAt
) {}