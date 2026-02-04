package com.swampgame.common.dto.response;


import com.swampgame.common.exception.ResourceNotFoundByIdException;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ErrorResponseById extends ErrorResponse {

    private final Number id;

    public ErrorResponseById(String message, String details, Number id) {
        super(message, details);
        this.id = id;
    }

    public ErrorResponseById(ResourceNotFoundByIdException exception) {
        super(exception.getMessage(), "Resource not found");
        this.id = exception.getId();
    }
    
}
