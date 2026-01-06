package com.swampgame.game.domain.model;

public record WebSocketSessionContext(
    String httpSessionId,
    Long userId,
    Long lobbyId
) {}
