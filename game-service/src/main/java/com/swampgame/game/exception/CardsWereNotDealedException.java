package com.swampgame.game.exception;

public class CardsWereNotDealedException extends RuntimeException {

    public CardsWereNotDealedException(Long lobbyId) {
        super(String.format("Cards were not dealed for lobby %d yet", lobbyId));
    }
    
}
