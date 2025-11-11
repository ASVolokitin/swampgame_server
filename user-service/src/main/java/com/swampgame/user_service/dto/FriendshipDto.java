package com.swampgame.user_service.dto;

import java.time.Instant;

public record FriendshipDto(
        Long requesterTelegramId,
        Long addresseeTelegramId,
        String status,
        Instant createdAt
) {}