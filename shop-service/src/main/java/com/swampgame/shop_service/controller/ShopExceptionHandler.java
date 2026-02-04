package com.swampgame.shop_service.controller;

import com.swampgame.common.dto.response.ErrorResponse;
import com.swampgame.common.exception.AbstractExceptionHandler;
import com.swampgame.shop_service.exception.DeathInPovertyException;
import com.swampgame.shop_service.exception.ItemNotFoundByIdException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ShopExceptionHandler extends AbstractExceptionHandler {

    @ExceptionHandler(ItemNotFoundByIdException.class)
    public ResponseEntity<?> handleResourceNotFoundByIdException(ItemNotFoundByIdException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                exception.getMessage(),  String.format("Item with id %s not found", exception.getId()));
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DeathInPovertyException.class)
    public ResponseEntity<?> handleDeathInPovertyException(DeathInPovertyException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                exception.getMessage(),  "Not enough money");
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }


    
}
