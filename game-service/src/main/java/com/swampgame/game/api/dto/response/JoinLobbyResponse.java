package com.swampgame.game.api.dto.response;

import com.swampgame.game.enums.LobbyAction;

public record JoinLobbyResponse (
    Long lobbyId,
    String lobbyWebSocketTopic,
    String status,
    LobbyAction LobbyAction
) {}
