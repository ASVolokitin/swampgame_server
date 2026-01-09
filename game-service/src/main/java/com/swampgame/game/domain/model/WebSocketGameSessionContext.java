package com.swampgame.game.domain.model;

public record WebSocketGameSessionContext(
    String httpSessionId,
    Long userId,
    Long lobbyId
) {}
