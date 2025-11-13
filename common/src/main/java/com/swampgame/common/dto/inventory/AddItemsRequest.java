package com.swampgame.common.dto.inventory;

import com.swampgame.common.dto.Request;
import jakarta.validation.constraints.NotNull;

public record AddItemsRequest(

    @NotNull
    Long userTelegramId,

    @NotNull
    Long itemId,

    @NotNull
    Integer itemCount

) implements Request {
} 