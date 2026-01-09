package com.swampgame.game.api.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@RequiredArgsConstructor
public class WsLobbyUserResponse<T> extends WsLobbyResponse<T> {
    private Long userId;
    private String displayName;
}
