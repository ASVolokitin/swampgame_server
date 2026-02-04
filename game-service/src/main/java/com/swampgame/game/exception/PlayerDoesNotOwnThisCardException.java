package com.swampgame.game.exception;

import com.swampgame.game.domain.model.Card;

public class PlayerDoesNotOwnThisCardException extends RuntimeException {
    public PlayerDoesNotOwnThisCardException(Long playerUserId, Card card) {
        super(String.format("Player %d does not own the card", playerUserId) + card.toString());
    }
}