package com.swampgame.game.component;

import com.swampgame.game.exception.PlayerNotInLobbyException;
import com.swampgame.game.exception.WebSocketLobbyIdIsNullException;
import com.swampgame.game.exception.WebSocketTokenIsNullException;
import com.swampgame.game.service.LobbyCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class StompAuthInterceptor implements ChannelInterceptor {

    private final LobbyCacheService lobbyCacheService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        if (message.getHeaders().get("simpMessageType") == SimpMessageType.CONNECT) {
            log.info("Interceptor: new connection registered");

            String token = "sample_token"; // TODO: ge token
            Long lobbyId = 123789L; // TODO: extract from token

            if (token == null)
                throw new WebSocketTokenIsNullException();
            if (lobbyId == null)
                throw new WebSocketLobbyIdIsNullException();

            Long userId = 123987L; // TODO: extract from token

            // if (!lobbyCacheService.get(lobbyId).containsPlayer(userId)) throw new
            // PlayerNotInLobbyException(userId, lobbyId); //TODO: uncomment and use when the real lobby
            // ID would be implemented

            accessor.getSessionAttributes().put("userId", userId);
            accessor.getSessionAttributes().put("lobbyId", lobbyId);
            // accessor.setNativeHeader("userId", String.valueOf(userId));
            // accessor.setNativeHeader("lobbyId", String.valueOf(lobbyId));

            System.out.println("New session attributes: " + accessor.getSessionAttributes());
        }

        return message;
    }
}