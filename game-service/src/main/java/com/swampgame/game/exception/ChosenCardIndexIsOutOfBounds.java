package com.swampgame.game.exception;

public class ChosenCardIndexIsOutOfBounds extends UnableToChooseCardException {

    public ChosenCardIndexIsOutOfBounds(Long userId, Long lobbyId, int chosenCardIndex) {
        super(userId, lobbyId, String.format("Chosen card index is out of bounds (should be in [0; 3], not %d", chosenCardIndex));
    }
    
}
