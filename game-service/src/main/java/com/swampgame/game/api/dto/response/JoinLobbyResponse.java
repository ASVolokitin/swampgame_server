package com.swampgame.game.api.dto.response;

public record JoinLobbyResponse (
    Long lobbyId,
    String lobbyWebSocketTopic,
    String status
) {}
