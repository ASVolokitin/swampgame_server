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
    private String displayName;
    private boolean host;
    private Card[] hand = new Card[4];

}