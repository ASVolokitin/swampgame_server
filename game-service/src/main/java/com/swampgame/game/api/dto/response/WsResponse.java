package com.swampgame.game.api.dto.response;

import com.swampgame.game.enums.WsEventType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@RequiredArgsConstructor
public class WsResponse<T> {
    private WsEventType eventType;
    private T payload;
    private Instant timestamp = Instant.now();
}
