package com.swampgame.common.dto.user.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DecreaseOrZeroizeUserBalanceRequest(
    @NotNull
    @Min(value = 0)
    Long userId,

    @NotNull
    @Positive
    Long amountOfMoneyToTake
) {}
