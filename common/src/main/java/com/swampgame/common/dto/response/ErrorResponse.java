package com.swampgame.common.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ErrorResponse {
    
    private final LocalDateTime timestamp;
    private final String message;
    private final String description;

    public ErrorResponse(String message, String description) {
        this.timestamp = LocalDateTime.now();
        this.message = message;
        this.description = description;
    }
}