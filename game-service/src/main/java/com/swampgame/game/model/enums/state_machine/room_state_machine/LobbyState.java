package com.swampgame.game.model.enums.state_machine.room_state_machine;

public enum LobbyState {
    LS_WAITING_FOR_PLAYERS,
    LS_GAME_IN_PROGRESS,
    LS_FIRST_FOLD_PROCESSED,
    LS_WAITING_FOR_OTHER_FOLDS,
    LS_SHOWING_RESULTS,
    LS_GAME_ENDED
}