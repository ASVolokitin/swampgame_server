package com.swampgame.game.config;

import com.swampgame.game.model.enums.state_machine.room_state_machine.RoomEvent;
import com.swampgame.game.model.enums.state_machine.room_state_machine.RoomState;
import com.swampgame.game.service.LobbyTimerService;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.statemachine.action.Action;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;

import java.util.EnumSet;

@Configuration
@EnableStateMachineFactory
@RequiredArgsConstructor
public class LobbyStateMachineConfig extends EnumStateMachineConfigurerAdapter<RoomState, RoomEvent> {

    private final SimpMessagingTemplate messagingTemplate;
    private final LobbyTimerService timerService;

    @Override
    public void configure(StateMachineConfigurationConfigurer<RoomState, RoomEvent> config) throws Exception {
        config
            .withConfiguration()
            .autoStartup(true)
            .listener(new LobbyStateMachineListener(messagingTemplate));
    }

    @Override
    public void configure(StateMachineStateConfigurer<RoomState, RoomEvent> states) throws Exception {
        states
            .withStates()
            .initial(RoomState.RS_WAITING_FOR_PLAYERS)
            .states(EnumSet.allOf(RoomState.class));
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<RoomState, RoomEvent> transitions) throws Exception {
        transitions
            .withExternal()
                .source(RoomState.RS_WAITING_FOR_PLAYERS)
                .target(RoomState.RS_COUNTDOWN_BEFORE_START)
                .event(RoomEvent.RE_COUNTDOWN_BEFORE_START_STARTED)
                .action(startCountdown())
            .and()
            .withExternal()
                .source(RoomState.RS_COUNTDOWN_BEFORE_START)
                .target(RoomState.RS_CHOOSING_CARD)
                .event(RoomEvent.RE_COUNTDOWN_BEFORE_START_ENDED)
                .action(startChoosingTimer())
            .and()
            .withExternal()
                .source(RoomState.RS_CHOOSING_CARD)
                .target(RoomState.RS_TRANSFERING_CARD)
                .event(RoomEvent.RE_COUNTDOWN_CHOOSING_CARD_ENDED)
                .action(transferCards())
            .and()
            .withExternal()
                .source(RoomState.RS_TRANSFERING_CARD)
                .target(RoomState.RS_CHOOSING_CARD)
                .event(RoomEvent.ROUND_COMPLETE)
                .action(nextTurn())
            .and()
            .withExternal()
                .source(RoomState.RS_CHOOSING_CARD)
                .target(RoomState.RS_FIRST_FOLD_PROCESSING)
                .event(RoomEvent.RE_FIRST_FOLD_REQUESTED)
                .action(processFirstFold())
            .and()
            .withExternal()
                .source(RoomState.RS_FIRST_FOLD_PROCESSING)
                .target(RoomState.RS_WAITING_FOR_OTHERS_TO_FOLD)
                .event(RoomEvent.RE_FIRST_FOLD_ACCEPTED)
                .action(notifyOthersToFold())
            .and()
            .withExternal()
                .source(RoomState.RS_WAITING_FOR_OTHERS_TO_FOLD)
                .target(RoomState.RS_OTHERS_FOLD_PROCESSING)
                .event(RoomEvent.RE_OTHERS_FOLD_REGISTERED)
                .action(determineLoser())
            .and()
            .withExternal()
                .source(RoomState.RS_OTHERS_FOLD_PROCESSING)
                .target(RoomState.RS_SHOWING_RESULTS)
                .event(RoomEvent.ROUND_COMPLETE)
                .action(showResults());
    }

    private Action<RoomState, RoomEvent> startCountdown() {
        // return ctx -> timerService.scheduleLobbyCountdown(ctx.getStateMachine().getId());
        return null;
    }

    private Action<RoomState, RoomEvent> startChoosingTimer() {
        // return ctx -> timerService.scheduleChoosingTimer(ctx.getStateMachine().getId());
        return null;
    }

    private Action<RoomState, RoomEvent> transferCards() {
        // return ctx -> messagingTemplate.convertAndSend("/topic/lobby/" + ctx.getStateMachine().getId(), new LobbyEventPayload());
        return null;
    }

    private Action<RoomState, RoomEvent> nextTurn() {
        return null;
    }

    private Action<RoomState, RoomEvent> processFirstFold() {
        return null;
    }

    private Action<RoomState, RoomEvent> notifyOthersToFold() {
        return null;
    }

    private Action<RoomState, RoomEvent> determineLoser() {
        return null;
    }

    private Action<RoomState, RoomEvent> showResults() {
        return null;
    }
}