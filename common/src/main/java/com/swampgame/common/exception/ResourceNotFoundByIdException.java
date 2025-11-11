package com.swampgame.common.exception;


import lombok.Data;
import lombok.EqualsAndHashCode;

import static com.swampgame.common.exception.ExceptionMessageBuilder.resourceNotFoundExceptionMessage;

@Data
@EqualsAndHashCode(callSuper=false)
public class ResourceNotFoundByIdException extends RuntimeException {
    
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
