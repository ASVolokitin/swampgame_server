package com.swampgame.game.config;

import com.swampgame.game.model.enums.state_machine.room_state_machine.RoomEvent;
import com.swampgame.game.model.enums.state_machine.room_state_machine.RoomState;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;
import org.springframework.statemachine.state.State;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class LobbyStateMachineListener extends StateMachineListenerAdapter<RoomState, RoomEvent> {

    private final SimpMessagingTemplate messagingTemplate;

    public void stateChanged(State<RoomState, RoomEvent> from, State<RoomState, RoomEvent> to, Long lobbyId) {
        RoomState fromState = from == null ? null : from.getId();
        RoomState toState = to == null ? null : to.getId();
        log.info("Lobby state changed: {} -> {}", fromState, toState);

        if (toState != null) {
            broadcastStateChange(toState, lobbyId);
        }
    }

    @Override
    public void eventNotAccepted(Message<RoomEvent> event) {
        log.warn("Event not accepted: {}", event);
    }

    public void stateMachineError(StateMachine<RoomState, RoomEvent> stateMachine, Long lobbyId, Exception exception) {
        log.error("State machine error in lobby {}: {}", stateMachine.getId(), exception.getMessage(), exception);
    }

    private void broadcastStateChange(RoomState newState, Long lobbyId) {
        messagingTemplate.convertAndSend(String.format("/topic/lobbies/%d/state/", lobbyId), newState);
    }
}