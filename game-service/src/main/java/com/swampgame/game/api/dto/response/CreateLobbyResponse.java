package com.swampgame.game.api.dto.response;

public record CreateLobbyResponse (
    Long lobbyId,
    String lobbyWebSocketTopic,
    String status
) {}
