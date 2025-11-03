package com.swampgame.common.dto.responseDto;

import java.time.LocalDateTime;

import com.swampgame.common.exception.ResourceNotFoundByIdException;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponseById {

    private final LocalDateTime timestamp;
    private final String message;
    private final Number id;

    public ErrorResponseById(String message, Number id) {
        this.message = message;
        this.id = id;
        this.timestamp = LocalDateTime.now();
    }

    public ErrorResponseById(ResourceNotFoundByIdException exception) {
        this.message = exception.getMessage();
        this.id = exception.getId();
        this.timestamp = LocalDateTime.now();
    }
    
}
