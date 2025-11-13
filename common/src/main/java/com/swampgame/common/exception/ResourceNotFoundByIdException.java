package com.swampgame.common.exception;


import lombok.*;

import static com.swampgame.common.exception.ExceptionMessageBuilder.resourceNotFoundExceptionMessage;

@EqualsAndHashCode(callSuper = true)
@Data
public class ResourceNotFoundByIdException extends ResourceNotFoundException {
    
    private final Number id;

    public ResourceNotFoundByIdException(String resource, Number id) {
        super(resourceNotFoundExceptionMessage(resource, id));
        this.id = id;
    }

    public ResourceNotFoundByIdException(Number id, String message) {
        super(message);
        this.id = id;
    }

}
