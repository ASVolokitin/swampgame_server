package com.swampgame.game.domain.model;

import com.swampgame.game.exception.CardsWereNotDealedException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class Player implements Serializable {

    private Long userId;
    private Long lobbyId;
    private Integer position;
    private int moneyEarned = 0;
    private int moneyTaken = 0;
    private String displayName;
    private boolean isHost;
    private Integer foldOrderNumber = null;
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

    public boolean checkFoldAbility() {
        if (hand == null)
            throw new CardsWereNotDealedException(lobbyId);
        for (int i = 0; i < hand.length; i++) {
            if (hand[i].rank != hand[0].rank)
                return false;
        }
        return true;
    }

    public void finePlayer(Integer fine) {
        this.moneyTaken += fine;
        log.info("[PLAYER] Player {} was fined by {}$, (total {}$)", this.displayName, fine, this.moneyTaken);
    }

}