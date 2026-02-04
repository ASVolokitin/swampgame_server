package com.swampgame.game.api.dto.response;

import com.swampgame.game.domain.model.Card;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class PlayerReceivedCardResponse {
    private String message;
    private Card card;
    private Long idx;
}
