package com.swampgame.game.domain.dto;

import java.time.Instant;

public record FriendshipDto(
        Long requesterTelegramId,
        Long addresseeTelegramId,
        String status,
        Instant createdAt
) {}
