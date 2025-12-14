package com.swampgame.game.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateLobbyRequest(

    String name,

    @NotNull
    Long hostUserId,
    
    @Min(value = 3)
    @Max(value = 13)
    @NotNull
    Integer capacity,

    @NotNull
    boolean isPrivate,

    String password,

    @Min(value = 5)
    @Max(value = 30)
    @NotNull
    Integer moveTimeout // in sec
) {}
