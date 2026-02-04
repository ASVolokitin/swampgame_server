package com.swampgame.user_service.dto.request;

import com.swampgame.common.dto.Request;
import jakarta.validation.constraints.NotNull;

public record SetPhotoRequest(

        @NotNull String photoUrl

) implements Request {
}
