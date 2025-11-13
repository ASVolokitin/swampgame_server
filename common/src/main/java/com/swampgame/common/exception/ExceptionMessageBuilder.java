package com.swampgame.common.exception;

public class ExceptionMessageBuilder {
    
    public static String resourceNotFoundExceptionMessage(String resource, Number id) {
        return String.format("%s not found with id %s", resource, id);
    }
}
