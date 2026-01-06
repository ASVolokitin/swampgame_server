package com.swampgame.game.domain.model;

import com.swampgame.game.enums.CardRank;
import com.swampgame.game.enums.CardSuit;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.io.Serializable;

@Builder
@AllArgsConstructor
public class Card implements Serializable {
    CardSuit suit;
    CardRank rank;

    @Override
    public String toString() {
        return "Card " + getValue();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;

        if (obj.getClass() != this.getClass()) {
            return false;
        }

        final Card other = (Card) obj;

        if (this.rank != other.rank) return false;
        if (this.suit != other.suit) return false;

        return true;

    }

    public String getValue() {
        return String.format("%s of %s", this.rank, this.suit);
    }
}