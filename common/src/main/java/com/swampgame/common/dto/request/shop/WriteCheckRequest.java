package com.swampgame.common.dto.request.shop;

import com.swampgame.common.dto.request.Request;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public record WriteCheckRequest(

        @NotNull
        Long userTelegramId,

        @NotNull
        @Min(value = 0)
        Long toPay

) implements Request {}
