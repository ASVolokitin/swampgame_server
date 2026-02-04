package com.swampgame.game.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class LeaderboardResult {
    private Long userId;
    private String displayName;
    private Integer place;
    private int moneyEarned;
    private int expEarned;
}
