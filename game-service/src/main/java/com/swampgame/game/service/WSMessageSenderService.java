package com.swampgame.game.service;

import com.swampgame.common.dto.user.UserDto;
import com.swampgame.game.component.WebSocketSessionRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class WSMessageSenderService {

    private final SimpMessagingTemplate messagingTemplate;
    private final WebSocketSessionRegistry sessionRegistry;

    public void notifyPlayerJoinedLobby(UserDto player, Long lobbyId) {
        messagingTemplate.convertAndSend(getLobbyWebSocketTopic(lobbyId),
                String.format("Player %s joined the lobby", getPlayerName(player)));
    }

    public void notifyPlayerLeftLobby(UserDto player, Long lobbyId) {
        messagingTemplate.convertAndSend(getLobbyWebSocketTopic(lobbyId),
                String.format("Player %s left the lobby", getPlayerName(player)));
    }
    
    public void sendPrivateMessage(Long lobbyId, Long userId, String message) {
        Set<String> targetSessions = sessionRegistry.getSessionsByLobbyAndUser(lobbyId, userId);
        
        for (String sessionId: targetSessions) {
            messagingTemplate.convertAndSendToUser(sessionId, "/queue/private", message);
        }
    }

    private String getLobbyWebSocketTopic(Long lobbyId) {
        return String.format("/topic/lobby/%d", lobbyId);
    }

    private String getPlayerName(UserDto player) {
        if (player.getUsername() != null)
            return player.getUsername();
        return player.getTelegramId().toString();
    }
}
