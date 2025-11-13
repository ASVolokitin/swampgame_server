package com.swampgame.user_service.dto.request.inventory;

import com.swampgame.common.dto.Request;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TakeawayItemRequest(

    @NotNull
    @Min(value = 0)
    Long userTelegramId,

    @NotNull
    @Min(value = 0)
    Long friendTelegramId,

    @NotNull
    @Min(value = 0)
    Long itemId


) implements Request {
    
}
