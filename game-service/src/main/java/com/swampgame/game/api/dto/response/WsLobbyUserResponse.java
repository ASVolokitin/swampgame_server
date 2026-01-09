package com.swampgame.game.api.dto.response;

import com.swampgame.game.enums.WsEventType;

import java.time.Instant;

public record WsLobbyUserResponse<T>(
    Long lobbyId,
    Long userId,
    String displayName,
    WsEventType eventType,
    T payload,
    Instant timestamp
) {}
