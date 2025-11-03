package com.swampgame.common.dto.response;

import java.time.Instant;

import com.swampgame.common.exception.ResourceNotFoundByIdException;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponseById {

    private final Instant timestamp;
    private final String message;
    private final Number id;

    public ErrorResponseById(String message, Number id) {
        this.message = message;
        this.id = id;
        this.timestamp = Instant.now();
    }

    public ErrorResponseById(ResourceNotFoundByIdException exception) {
        this.message = exception.getMessage();
        this.id = exception.getId();
        this.timestamp = Instant.now();
    }
    
}
