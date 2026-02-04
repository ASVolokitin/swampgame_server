package com.swampgame.common.exception;

public class SQLConstraintViolationException extends RuntimeException {

    public SQLConstraintViolationException(String message) {
        super(message);
    }
    
}
