package com.swampgame.game.config;

import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyEvent;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyState;
// import com.swampgame.game.service.LobbyTimerService;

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
public class LobbyStateMachineConfig extends EnumStateMachineConfigurerAdapter<LobbyState, LobbyEvent> {

    private final SimpMessagingTemplate messagingTemplate;
    // private final LobbyTimerService timerService;

    @Override
    public void configure(StateMachineConfigurationConfigurer<LobbyState, LobbyEvent> config) throws Exception {
        config
            .withConfiguration()
            .autoStartup(true)
            .listener(new LobbyStateMachineListener(messagingTemplate));
    }

    @Override
    public void configure(StateMachineStateConfigurer<LobbyState, LobbyEvent> states) throws Exception {
        states
            .withStates()
            .initial(LobbyState.LS_WAITING_FOR_PLAYERS)
            .states(EnumSet.allOf(LobbyState.class));
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<LobbyState, LobbyEvent> transitions) throws Exception {
        transitions
            .withExternal()
                .source(LobbyState.LS_WAITING_FOR_PLAYERS)
                .target(LobbyState.LS_COUNTDOWN_BEFORE_START)
                .event(LobbyEvent.LE_COUNTDOWN_BEFORE_START_STARTED)
                .action(startCountdown())
            .and()
            .withExternal()
                .source(LobbyState.LS_COUNTDOWN_BEFORE_START)
                .target(LobbyState.LS_CHOOSING_CARD)
                .event(LobbyEvent.LE_COUNTDOWN_BEFORE_START_ENDED)
                .action(startChoosingTimer())
            .and()
            .withExternal()
                .source(LobbyState.LS_CHOOSING_CARD)
                .target(LobbyState.LS_TRANSFERING_CARD)
                .event(LobbyEvent.LE_COUNTDOWN_CHOOSING_CARD_ENDED)
                .action(transferCards())
            .and()
            .withExternal()
                .source(LobbyState.LS_TRANSFERING_CARD)
                .target(LobbyState.LS_CHOOSING_CARD)
                .event(LobbyEvent.ROUND_COMPLETE)
                .action(nextTurn());
            // .and()
            // .withExternal()
            //     .source(LobbyState.LS_CHOOSING_CARD)
            //     .target(LobbyState.LS_FIRST_FOLD_PROCESSING)
            //     .event(LobbyEvent.LE_FIRST_FOLD_REQUESTED)
            //     .action(processFirstFold())
            // .and()
            // .withExternal()
            //     .source(LobbyState.LS_FIRST_FOLD_PROCESSING)
            //     .target(LobbyState.LS_WAITING_FOR_OTHERS_TO_FOLD)
            //     .event(LobbyEvent.LE_FIRST_FOLD_ACCEPTED)
            //     .action(notifyOthersToFold())
            // .and()
            // .withExternal()
            //     .source(LobbyState.LS_WAITING_FOR_OTHERS_TO_FOLD)
            //     .target(LobbyState.LS_OTHERS_FOLD_PROCESSING)
            //     .event(LobbyEvent.LE_OTHERS_FOLD_REGISTERED)
            //     .action(determineLoser())
            // .and()
            // .withExternal()
            //     .source(LobbyState.LS_OTHERS_FOLD_PROCESSING)
            //     .target(LobbyState.LS_SHOWING_RESULTS)
            //     .event(LobbyEvent.ROUND_COMPLETE)
            //     .action(showResults());
    }

    private Action<LobbyState, LobbyEvent> startCountdown() {
        // return ctx -> timerService.scheduleLobbyCountdown(ctx.getStateMachine().getId());
        return null;
    }

    private Action<LobbyState, LobbyEvent> startChoosingTimer() {
        // return ctx -> timerService.scheduleChoosingTimer(ctx.getStateMachine().getId());
        return null;
    }

    private Action<LobbyState, LobbyEvent> transferCards() {
        // return ctx -> messagingTemplate.convertAndSend("/topic/lobby/" + ctx.getStateMachine().getId(), new LobbyEventPayload());
        return null;
    }

    private Action<LobbyState, LobbyEvent> nextTurn() {
        return null;
    }

    // private Action<LobbyState, LobbyEvent> processFirstFold() {
    //     return null;
    // }

    // private Action<LobbyState, LobbyEvent> notifyOthersToFold() {
    //     return null;
    // }

    // private Action<LobbyState, LobbyEvent> determineLoser() {
    //     return null;
    // }

    // private Action<LobbyState, LobbyEvent> showResults() {
    //     return null;
    // }
}