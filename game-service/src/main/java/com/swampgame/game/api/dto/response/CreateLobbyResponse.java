package com.swampgame.game.api.dto.response;

import com.swampgame.game.enums.LobbyAction;

public record CreateLobbyResponse (
    Long lobbyId,
    String lobbyWebSocketTopic,
    String status,
    LobbyAction lobbyAction
) {}
