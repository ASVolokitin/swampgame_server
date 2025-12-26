package com.swampgame.game.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.swampgame.common.dto.response.ErrorResponse;
import com.swampgame.common.exception.AbstractExceptionHandler;

@RestControllerAdvice
public class LobbyExceptionHandler extends AbstractExceptionHandler {

    @ExceptionHandler(InvalidLobbyPasswordException.class)
    public ResponseEntity<?> handleInvalidLobbyPasswordException(InvalidLobbyPasswordException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Incorrect password for a private lobby");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(LobbyCapacityExceededException.class)
    public ResponseEntity<?> handleLobbyCapacityExceededException(LobbyCapacityExceededException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "This lobby is already full");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(LobbyNotFoundByIdException.class)
    public ResponseEntity<?> handleLobbyNotFoundByIdException(LobbyNotFoundByIdException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Lobby was not found by this ID");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(LobbyCacheNotFoundByIdException.class)
    public ResponseEntity<?> handleLobbyCacheNotFoundByIdException(LobbyCacheNotFoundByIdException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Lobby cache was not found by this ID");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(LobbyPasswordNotSetException.class)
    public ResponseEntity<?> handleLobbyPasswordNotSetException(LobbyPasswordNotSetException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Password is still undefined for this private lobby");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PlayerAlreadyInLobbyException.class)
    public ResponseEntity<?> handlePlayerAlreadyInLobbyException(PlayerAlreadyInLobbyException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "The player is already in a lobby");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PlayerNotInLobbyException.class)
    public ResponseEntity<?> handlePlayerNotInLobbyException(PlayerNotInLobbyException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "The player is not in the lobby");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AbuseOfAuthorityException.class)
    public ResponseEntity<?> handleAbuseOfAuthorityException(AbuseOfAuthorityException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Abuse of authority detected");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(GameAlreadyStartedException.class)
    public ResponseEntity<?> handleGameAlreadyStartedException(GameAlreadyStartedException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Game already started");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PlayerDoesNotOwnThisCardException.class)
    public ResponseEntity<?> handlePlayerDoesNotOwnThisCardException(PlayerDoesNotOwnThisCardException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Player does not own this card");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    
}