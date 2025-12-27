package com.swampgame.game.exception;

import com.swampgame.common.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
@Slf4j
public class LobbyNonRestExceptionHandler {

    @MessageExceptionHandler(LobbyCacheNotFoundByIdException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handleLobbyCacheNotFoundByIdException(LobbyCacheNotFoundByIdException exception) {
        log.info("Lobby cache not found by ID: {}", exception.getMessage());
        return new ErrorResponse(
            exception.getMessage(), 
            "Lobby cache was not found by this ID"
        );
    }

    @MessageExceptionHandler(PlayerDoesNotOwnThisCardException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handlePlayerDoesNotOwnThisCardException(PlayerDoesNotOwnThisCardException exception) {
        log.info("Player does not own this card: {}", exception.getMessage());
        return new ErrorResponse(
            exception.getMessage(), 
            "Player does not own this card"
        );
    }

    @MessageExceptionHandler(PlayerNotInLobbyException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handlePlayerNotInLobbyException(PlayerNotInLobbyException exception) {
        log.info("Player not in lobby: {}", exception.getMessage());
        return new ErrorResponse(
            exception.getMessage(), 
            "Player is not in this lobby"
        );
    }
}
