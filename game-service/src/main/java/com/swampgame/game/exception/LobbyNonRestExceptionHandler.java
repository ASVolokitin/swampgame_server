package com.swampgame.game.exception;

import com.swampgame.common.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class LobbyNonRestExceptionHandler {

    @MessageExceptionHandler(MessageConversionException.class)
    @SendToUser("/queue/errors") 
    public ErrorResponse handleMessageConversionException(MessageConversionException exception) {
        log.info("Unable to read JSON from the WebSocket message");
        return new ErrorResponse(
            "Invalid message format", 
            "Could not parse your message. Please check the JSON format."
        );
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

    @ExceptionHandler(PlayerDoesNotOwnThisCardException.class)
    public ResponseEntity<?> handlePlayerDoesNotOwnThisCardException(PlayerDoesNotOwnThisCardException exception) {
        ErrorResponse errorResponse = new ErrorResponse(exception.getMessage(), "Player does not own this card");
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
}
