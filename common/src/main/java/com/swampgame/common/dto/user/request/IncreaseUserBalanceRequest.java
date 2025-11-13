package com.swampgame.common.dto.user.request;

import com.swampgame.common.dto.Request;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record IncreaseUserBalanceRequest (

    @NotNull
    @Min(value = 0)
    Long telegramId,

    @NotNull
    Long delta
    
) implements Request {}
