package com.swampgame.game.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swampgame.game.api.dto.response.WsEnvelope;
import com.swampgame.game.domain.model.Card;
import com.swampgame.game.enums.WsEventType;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LobbyNotificationService {

    private static final String LOBBY_TOPIC = "/topic/lobby.%d";
    private static final String PLAYER_QUEUE = "/queue/player.%d";

    private final SimpMessagingTemplate messagingTemplate;
    // private final ObjectMapper objectMapper;

    public void notifyPlayerReceivedCard(Long playerId, Card card) {
        messagingTemplate.convertAndSend(queue(playerId), wrap(WsEventType.PLAYER_RECIEVED_CARD, card));
    }

    // public void sendToPlayerInLobby(Long lobbyId, Long playerId, T payload) {
        
    // }

    // public void broadcastLobbySnapshot(Long lobbyId, LobbySnapshotDto snapshot) {
    // messagingTemplate.convertAndSend(
    // destination(lobbyId),
    // wrap(EventType.LOBBY_SNAPSHOT, snapshot)
    // );
    // }

    // public void broadcastCountdownTick(Long lobbyId, CountdownTickDto payload) {
    // messagingTemplate.convertAndSend(
    // destination(lobbyId),
    // wrap(EventType.COUNTDOWN_TICK, payload)
    // );
    // }

    // public void notifyTurnPrompt(Long playerId, TurnPromptDto prompt) {
    // messagingTemplate.convertAndSend(
    // queue(playerId),
    // wrap(EventType.TURN_PROMPT, prompt)
    // );
    // }

    // public void broadcastFinishRaceStatus(Long lobbyId, FinishRaceDto payload) {
    // messagingTemplate.convertAndSend(
    // destination(lobbyId),
    // wrap(EventType.FINISH_STATUS, payload)
    // );
    // }

    private String destination(Long lobbyId) {
        return String.format(LOBBY_TOPIC, lobbyId);
    }

    private String queue(Long playerId) {
        return String.format(PLAYER_QUEUE, playerId);
    }

    private <T> WsEnvelope<T> wrap(WsEventType type, T payload) {
        return new WsEnvelope<>(type, payload, Instant.now());
    }
}