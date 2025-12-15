package com.swampgame.game.api.dto.response;

import com.swampgame.game.enums.WsEventType;

import java.time.Instant;

public record WsEnvelope<T>(WsEventType type, T payload, Instant timestamp) {}

