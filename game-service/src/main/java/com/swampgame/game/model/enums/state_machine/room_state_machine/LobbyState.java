package com.swampgame.game.model.enums.state_machine.room_state_machine;

public enum LobbyState {
    LS_WAITING_FOR_PLAYERS,
    LS_COUNTDOWN_BEFORE_START,
    LS_CHOOSING_CARD,
    LS_TRANSFERING_CARD,
    LS_FIRST_FOLD_PROCESSED,
    LS_GAME_ENDED
}