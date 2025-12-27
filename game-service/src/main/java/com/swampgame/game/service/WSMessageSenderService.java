package com.swampgame.game.service;

import com.swampgame.common.dto.user.UserDto;
import com.swampgame.game.component.WebSocketSessionHandler;
import com.swampgame.game.controller.WebSocketEventListener;
import com.swampgame.game.domain.model.PrivateMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WSMessageSenderService {

    private final SimpMessagingTemplate messagingTemplate;
    private final WebSocketSessionHandler sessionHandler;

    public void notifyPlayerJoinedLobby(UserDto player, Long lobbyId) {
        messagingTemplate.convertAndSend(getLobbyWebSocketTopic(lobbyId),
                String.format("Player %s joined the lobby", getPlayerName(player)));
    }

    public void notifyPlayerLeftLobby(UserDto player, Long lobbyId) {
        messagingTemplate.convertAndSend(getLobbyWebSocketTopic(lobbyId),
                String.format("Player %s left the lobby", getPlayerName(player)));
    }

    // @MessageMapping("/private-message")
    // public void sendPrivateMessage(PrivateMessage msg) {
    //     String sessionId = sessionHandler.getSessionId(msg.getTargetUserId());
    //     log.info("target session id: " + sessionId);
    //     if (sessionId != null) {
    //         messagingTemplate.convertAndSendToUser(
    //                 sessionId,
    //                 "/queue/messages",
    //                 msg.getContent());
    //     }
    // }

    public void sendPrivateMessage(PrivateMessage msg) {
        String sessionId = sessionHandler.getSessionId(msg.getTargetUserId());
        log.info("Sending private message to userId: {}, sessionId: {}",
                msg.getTargetUserId(), sessionId);

        if (sessionId != null) {
            messagingTemplate.convertAndSendToUser(
                    msg.getTargetUserId(), // Используйте userId, а не sessionId
                    "/queue/private",
                    msg);
            System.out.print("Private message sent");
        } else {
            log.warn("User {} not connected", msg.getTargetUserId());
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
