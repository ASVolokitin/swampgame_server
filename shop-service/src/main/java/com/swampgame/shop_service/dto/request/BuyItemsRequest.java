package com.swampgame.shop_service.dto.request;

import com.swampgame.common.dto.Request;
import jakarta.validation.constraints.NotNull;

public record BuyItemsRequest(

        @NotNull
        Long userTelegramId,

        @NotNull
        Long itemId,

        @NotNull
        Integer itemCount

) implements Request {
}
