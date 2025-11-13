package com.swampgame.user_service.dto.request;

import com.swampgame.common.dto.request.Request;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record FriendshipRequest(

    @NotNull
    @Min(value = 0)
    Long requesterTelegramId,

    @NotNull
    @Min(value = 0)
    Long addresseeTelegramId

)
implements Request {}
