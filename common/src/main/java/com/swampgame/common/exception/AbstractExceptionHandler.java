package com.swampgame.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.swampgame.common.dto.responseDto.ErrorResponseById;

public abstract class AbstractExceptionHandler {
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<?> handleHttpRequestMethodNotSupportedException(
        HttpRequestMethodNotSupportedException exception) {
        return new ResponseEntity<>("HTTP method not supported", HttpStatus.METHOD_NOT_ALLOWED);
    }
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<?> handleResourceNotFoundException(ResourceNotFoundByIdException exception) {
        ErrorResponseById errorResponse = new ErrorResponseById(exception.getMessage(), exception.getId());
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
}
