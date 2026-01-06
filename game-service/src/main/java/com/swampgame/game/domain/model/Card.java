package com.swampgame.game.domain.model;

import com.swampgame.game.enums.CardRank;
import com.swampgame.game.enums.CardSuit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

import java.io.Serializable;

@Value
@Builder
@AllArgsConstructor
public class Card implements Serializable {
    CardSuit suit;
    CardRank rank;

    @Override
    public String toString() {
        return "Card " + getValue();
    }

    public String getValue() {
        return String.format("%s of %s", this.rank, this.suit);
    }
}