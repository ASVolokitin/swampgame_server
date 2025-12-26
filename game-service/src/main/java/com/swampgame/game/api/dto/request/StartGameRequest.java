package com.swampgame.game.api.dto.request;

import jakarta.validation.constraints.NotNull;

public record StartGameRequest(

    @NotNull
    Long hostUserId,

    @NotNull
    Long lobbyId
) {
    
}
