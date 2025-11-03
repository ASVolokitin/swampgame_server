package com.swampgame.common.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class ResourceNotFoundByIdException extends RuntimeException {
    
    private final Number id;

    public ResourceNotFoundByIdException(String message, String resource, Number id) {
        super(String.format("%s was not foubd with id %d", resource, id));
        this.id = id;
    }

}
