package com.swampgame.user_service.controller;

import com.swampgame.common.dto.response.ErrorResponse;
import com.swampgame.common.exception.AbstractExceptionHandler;
import com.swampgame.user_service.exception.FriendshipAlreadyExistsException;
import com.swampgame.user_service.exception.FriendshipDoesNotExistException;
import com.swampgame.user_service.exception.UnableToPickItemFromFriendException;
import com.swampgame.user_service.exception.UserDoesNotHaveItemException;
import com.swampgame.user_service.exception.UserDoesNotShareItemException;
import com.swampgame.user_service.exception.UserNotFoundByTelegramIdException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class UserExceptionHandler extends AbstractExceptionHandler {
    
    @ExceptionHandler(UserNotFoundByTelegramIdException.class)
    public ResponseEntity<?> handleResourceNotFoundByIdException(UserNotFoundByTelegramIdException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
            exception.getMessage(),  String.format("User with id %d not found", exception.getId()));
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(FriendshipAlreadyExistsException.class)
    public ResponseEntity<?> handleFriendshipAlreadyExistsException(FriendshipAlreadyExistsException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Friendship already exists");
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(FriendshipDoesNotExistException.class)
    public ResponseEntity<?> handleFriendshipDoesNotExistException(FriendshipDoesNotExistException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Friendship does not exist");
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserDoesNotHaveItemException.class)
    public ResponseEntity<?> handleUserDoesNotHaveItemException(UserDoesNotHaveItemException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "User does not have this item");
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserDoesNotShareItemException.class)
    public ResponseEntity<?> handleUserDoesNotShareItemException(UserDoesNotShareItemException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "User does not share this item with this user");
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UnableToPickItemFromFriendException.class)
    public ResponseEntity<?> handleUnableToPickItemFromFriendException(UnableToPickItemFromFriendException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Unable to pick item from a friend");
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }
}
