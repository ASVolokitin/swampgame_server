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
        log.info("[EX_HANDLER] Lobby cache not found by ID: {}", exception.getMessage());
        return new ErrorResponse(
            exception.getMessage(), 
            "Lobby cache was not found by this ID"
        );
    }

    @MessageExceptionHandler(PlayerDoesNotOwnThisCardException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handlePlayerDoesNotOwnThisCardException(PlayerDoesNotOwnThisCardException exception) {
        log.info("[EX_HANDLER] Player does not own this card: {}", exception.getMessage());
        return new ErrorResponse(
            exception.getMessage(), 
            "Player does not own this card"
        );
    }

    @MessageExceptionHandler(PlayerNotInLobbyException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handlePlayerNotInLobbyException(PlayerNotInLobbyException exception) {
        log.info("[EX_HANDLER] Player not in lobby: {}", exception.getMessage());
        return new ErrorResponse(
            exception.getMessage(), 
            "Player is not in this lobby"
        );
    }

    @MessageExceptionHandler(PlayerAlreadyFoldedException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handlePlayerAlreadyFoldedException(PlayerAlreadyFoldedException exception) {
        log.info("[EX_HANDLER] Player already folded: {}", exception.getMessage());
        return new ErrorResponse(
            exception.getMessage(), 
            "Player already folded"
        );
    }

    @MessageExceptionHandler(PlayerIllegalFoldException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handlePlayerIllegalFoldException(PlayerIllegalFoldException exception) {
        log.info("[EX_HANDLER] Player tried to fold illegally: {}", exception.getMessage());
        return new ErrorResponse(
            exception.getMessage(), 
            "Player tried to fold illegally"
        );
    }

    @MessageExceptionHandler(CardsWereNotDealedException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handleCardsWereNotDealedException(CardsWereNotDealedException exception) {
        log.info("[EX_HANDLER]: {}", exception.getMessage());
        return new ErrorResponse(
            exception.getMessage(), 
            "Cards were not dealed for this lobby yet"
        );
    }

    @MessageExceptionHandler(ChosenCardIndexIsOutOfBounds.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handleChosenCardIndexIsOutOfBounds(ChosenCardIndexIsOutOfBounds exception) {
        log.info("[EX_HANDLER]: {}", exception.getMessage());
        return new ErrorResponse(
            exception.getMessage(), 
            "Chosen card index is out of bounds"
        );
    }

    @MessageExceptionHandler
    @SendToUser("/queue/errors")
    public ErrorResponse handleException(Exception ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), "STOMP Error");
        log.error("STOMP error: {}", ex.getMessage(), ex);
        return error;
    }
}
