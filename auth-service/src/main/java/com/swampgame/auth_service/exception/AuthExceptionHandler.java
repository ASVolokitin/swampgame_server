package com.swampgame.auth_service.exception;

import com.swampgame.common.dto.response.ErrorResponse;
import com.swampgame.common.exception.AbstractExceptionHandler;
import com.swampgame.common.jwt.JWTException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class AuthExceptionHandler extends AbstractExceptionHandler {

    @ExceptionHandler(JWTException.class)
    public ResponseEntity<?> handleJWTException(JWTException exception) {
        log.warn("JWT exception ocurred: {}", exception.getMessage());
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "JWT exception ocurred");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

}
