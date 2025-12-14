package com.swampgame.game.api.dto.request;

import jakarta.validation.constraints.NotNull;

public record LeaveLobbyRequest(

    @NotNull
    Long userId,

    @NotNull
    Long lobbyId,

    @NotNull
    String password
) {
    
}
