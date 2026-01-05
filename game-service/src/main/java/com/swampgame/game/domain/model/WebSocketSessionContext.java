package com.swampgame.game.domain.model;

public record WebSocketSessionContext(
    String sessionId,
    Long userId,
    Long lobbyId
) {}
