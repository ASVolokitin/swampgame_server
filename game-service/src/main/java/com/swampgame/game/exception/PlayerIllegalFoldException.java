package com.swampgame.game.exception;

public class PlayerIllegalFoldException extends RuntimeException {

    public PlayerIllegalFoldException(Long userId, Long lobbyId) {
        super(String.format("Player (id = %d) from lobby %d tried to fold without having a correct combination",
                userId, lobbyId));
    }

}
