package com.swampgame.common.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
public class ResourceNotFoundByEntityTypeException extends ResourceNotFoundException {

    private final String entityType;

    public ResourceNotFoundByEntityTypeException(String message, String entityType) {
        super(message);
        this.entityType = entityType;
    }

}
