package com.swampgame.game.api.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class WsLobbyResponse<T> extends WsResponse<T> {
    private Long lobbyId;
}