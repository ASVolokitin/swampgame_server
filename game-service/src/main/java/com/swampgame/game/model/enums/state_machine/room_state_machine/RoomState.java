package com.swampgame.game.model.enums.state_machine.room_state_machine;

public enum RoomState {
    RS_WAITING_FOR_PLAYERS,
    RS_COUNTDOWN_BEFORE_START,
    RS_CHOOSING_CARD,
    RS_TRANSFERING_CARD,
    RS_FIRST_FOLD_PROCESSING,
    RS_WAITING_FOR_OTHERS_TO_FOLD,
    RS_OTHERS_FOLD_PROCESSING,
    RS_SHOWING_RESULTS
}