package com.swampgame.common.dto.user.request;

import com.swampgame.common.dto.Request;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record IncreaseUserExpRequest (

    @NotNull
    @Min(value = 0)
    Long userId,

    @NotNull
    Integer addedExp
    
) implements Request {}
