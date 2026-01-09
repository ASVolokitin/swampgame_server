package com.swampgame.game.service;

import com.swampgame.game.api.dto.response.WsLobbyUserResponse;
import com.swampgame.game.domain.model.Player;
import com.swampgame.game.enums.WsEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class WSMessageSenderService {

    private final SimpMessagingTemplate messagingTemplate;

    public void notifyPlayerJoinedLobby(Player player, Long lobbyId) {
        // messagingTemplate.convertAndSend(getLobbyWebSocketTopic(lobbyId),
        // String.format("Player %s joined the lobby", getPlayerName(player)));

        messagingTemplate.convertAndSend(getLobbyListTopic(),
                constructWsMessage(WsEventType.PLAYER_JOINED_LOBBY, lobbyId, player,
                        String.format("Player %s joined the lobby %d", player.getDisplayName(), lobbyId)));
    }

    public void notifyPlayerLeftLobby(Player player, Long lobbyId) {
        // messagingTemplate.convertAndSend(getLobbyWebSocketTopic(lobbyId),
        // String.format("Player %s left the lobby", getPlayerName(player)));

        messagingTemplate.convertAndSend(getLobbyListTopic(),
                constructWsMessage(WsEventType.PLAYER_LEFT_LOBBY, lobbyId, player,
                        String.format("Player %s joined the lobby %d", player.getDisplayName(), lobbyId)));
    }

    private void sendPrivateMessage(String userId, String payload) {
        messagingTemplate.convertAndSendToUser(userId, "/queue/private", payload);
    }

    public void sendPrivateMessageToTargetSet(Set<String> sessionIds, String payload) {
        for (String sessionId : sessionIds)
            sendPrivateMessage(sessionId, payload);
    }

    // private String getLobbyWebSocketTopic(Long lobbyId) {
    //     return String.format("/topic/lobby/%d", lobbyId);
    // }

    // private String getPlayerName(UserDto player) {
    //     if (player.getUsername() != null)
    //         return player.getUsername();
    //     return player.getTelegramId().toString();
    // }

    private String getLobbyListTopic() {
        return "/topic/lobbies";
    }

    private WsLobbyUserResponse<String> constructWsMessage(WsEventType eventType, Long lobbyId, Player player,
            String message) {

        return new WsLobbyUserResponse<String>(lobbyId, player.getUserId(), player.getDisplayName(), eventType, message,
                Instant.now());
    }
}
