package com.swampgame.game.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Player implements Serializable {

    private Long userId;
    private Long lobbyId;
    private Integer position;
    private String displayName;
    private boolean isHost;
    private Card[] hand = new Card[4];
    private int selectedCardIndex = 0;

    public void giveCard(Card card, byte index) {
        hand[index] = card;
    }

    public Card getCard(byte index) {
        return hand[index];
    }

    public void setSelectedCardIndex(int selectedCardIndex) {
        this.selectedCardIndex = selectedCardIndex;
    }

}