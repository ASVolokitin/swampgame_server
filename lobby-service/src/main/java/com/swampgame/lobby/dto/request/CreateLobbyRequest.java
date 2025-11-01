package com.swampgame.lobby.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateLobbyRequest(
    
    @Min(value = 3)
    @Max(value = 13)
    @NotNull
    Integer maxPlayersAmount,

    @NotNull
    boolean isPrivate,

    @Min(value = 5)
    @Max(value = 30)
    @NotNull
    Integer timeout // in sec
) {}
