package com.swampgame.common.exception;

import com.swampgame.common.dto.responseDto.ErrorResponseById;

public class ExceptionMessageBuilder {
    
    public ErrorResponseById resourceNotFoundExceptionMessage(String resource, Number id) {
        return new ErrorResponseById(String.format("%s was not found with id %d", resource, id), id);
    }
}
