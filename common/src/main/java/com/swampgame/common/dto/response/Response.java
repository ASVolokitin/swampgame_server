package com.swampgame.common.dto.response;

import lombok.Data;

import java.time.Instant;

@Data
public class Response {

    String message;
    Instant timestamp = Instant.now();

    public Response (String message) {
        this.message = message;
    }
}
