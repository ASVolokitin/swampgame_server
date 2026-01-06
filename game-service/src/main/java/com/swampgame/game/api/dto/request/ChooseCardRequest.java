package com.swampgame.game.api.dto.request;

import com.swampgame.game.domain.model.Card;

public record ChooseCardRequest(
    Card chosenCard
) {}