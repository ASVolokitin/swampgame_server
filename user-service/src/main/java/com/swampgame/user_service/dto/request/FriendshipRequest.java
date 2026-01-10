package com.swampgame.user_service.dto.request;

import com.swampgame.common.dto.Request;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record FriendshipRequest(

    @NotNull
    @Min(0)
    Long requesterUserId,

    @NotNull
    @Min(0)
    Long addresseeUserId

) implements Request {}
