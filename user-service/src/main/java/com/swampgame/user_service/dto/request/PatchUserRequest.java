package com.swampgame.user_service.dto.request;

import com.swampgame.common.dto.Request;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PatchUserRequest (

    @NotNull
    Long telegramId,

    String username,

    @Positive
    Integer level,

    @Min(value = 0)
    Integer xp,

    @Min(value = 0)
    Long balance
    
) implements Request {}
