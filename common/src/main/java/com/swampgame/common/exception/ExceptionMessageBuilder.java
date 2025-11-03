package com.swampgame.common.exception;

public class ExceptionMessageBuilder {
    
    public static String resourceNotFoundExceptionMessage(String resource, Number id) {
        return String.format("%s was not found with id %d", resource, id);
    }
}
