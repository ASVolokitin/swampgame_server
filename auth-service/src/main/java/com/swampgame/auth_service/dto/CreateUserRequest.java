package com.swampgame.auth_service.dto;

import com.swampgame.common.dto.Request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateUserRequest(

        @NotNull @Min(value = 0) Long telegramId,

        String username,

        String photoUrl


) implements Request {
}