package com.swampgame.common.model;

public record Lobby (
    Long id,
    Long GameSessionId,
    Long creatorId,
    Integer maxPlayersAmount,
    Integer currentPlayersAmount,
    boolean isPrivate,
    String password

) {}
