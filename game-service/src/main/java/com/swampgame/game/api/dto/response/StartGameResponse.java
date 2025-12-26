package com.swampgame.game.api.dto.response;

import com.swampgame.game.enums.LobbyAction;

public record StartGameResponse(
    Long lobbyId,
    String status,
    LobbyAction lobbyAction
) {}
