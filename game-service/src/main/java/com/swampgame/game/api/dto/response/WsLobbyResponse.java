package com.swampgame.game.api.dto.response;

import com.swampgame.game.enums.WsEventType;

import java.time.Instant;

public record WsLobbyResponse<T>(
    Long lobbyId,
    WsEventType eventType,
    T payload,
    Instant timestamp
) {}
