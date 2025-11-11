package com.swampgame.user_service.dto.request;

import com.swampgame.common.dto.request.Request;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

public record PatchUserRequest (

    String username,

    @Positive
    Integer level,

    @Min(value = 0)
    Integer xp,

    @Min(value = 0)
    Long balance
    
) implements Request {}
