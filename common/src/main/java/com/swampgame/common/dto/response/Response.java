package com.swampgame.common.dto.response;

import java.time.Instant;

public record Response(
        Number entityId,
        String message,
        Instant timestamp
) {
    public Response(Number entityId, String message) {
        this(entityId, message, Instant.now());
    }
}