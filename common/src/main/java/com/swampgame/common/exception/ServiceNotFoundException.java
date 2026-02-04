package com.swampgame.common.exception;

public class ServiceNotFoundException extends RuntimeException {

    public ServiceNotFoundException(String message) {
        super("Service was not found");
    }
    
}
