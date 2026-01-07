package com.swampgame.game.exception;

public class PlayerAlreadyFoldedException extends RuntimeException {

    public PlayerAlreadyFoldedException(Long userId, Long lobbyId) {
        super(String.format("Player (id = %d) already folded cards in lobby %d", userId, lobbyId));
    }
    
}
