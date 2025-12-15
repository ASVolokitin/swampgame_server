package com.swampgame.game.domain.model;

import com.swampgame.game.enums.CardRank;
import com.swampgame.game.enums.CardSuit;
import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.util.Map;

@Value
@Builder
public class Card implements Serializable {
    CardSuit suit;
    CardRank rank;
    boolean isBoost;
    Map<String, Object> meta;
}