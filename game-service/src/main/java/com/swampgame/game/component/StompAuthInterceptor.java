package com.swampgame.game.component;

import com.swampgame.common.exception.ResourceNotFoundByIdException;
import com.swampgame.game.exception.WebSocketLobbyIdIsNullException;
import com.swampgame.game.exception.WebSocketTokenIsNullException;
import com.swampgame.game.feign.IAuthClient;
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

    private final IAuthClient authClient;
    private final LobbyCacheService lobbyCacheService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        if (message.getHeaders().get("simpMessageType") == SimpMessageType.CONNECT) {
            log.info("Interceptor: new connection registered");

            String token = "eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MTAsImV4cCI6MTc2NzY5OTM3MiwiaWF0IjoxNzY3Njk1NzcyLCJ0ZWxlZ3JhbVVzZXIiOnsiaWQiOjExMDQyMDA2LCJmaXJzdF9uYW1lIjoic2FzaGthIiwibGFzdF9uYW1lIjoidm9sb2tpdGluIiwidXNlcm5hbWUiOiJlbHlwc29lZWQiLCJsYW5ndWFnZV9jb2RlIjoicnUiLCJpc19ib3QiOm51bGwsImlzX3ByZW1pdW0iOnRydWUsImFkZGVkX3RvX2F0dGFjaG1lbnRfbWVudSI6bnVsbCwiYWxsb3dzX3dyaXRlX3RvX3BtIjpudWxsLCJwaG90b191cmwiOm51bGx9fQ.s6NBBtZ0minuqLUOEigAXOSQ7_8T_K3vsaWlgvVs5pw"; // TODO: extract token from WS_CONNECT message
            Long lobbyId = 123789L; // TODO: extract from WS_CONNECT message

            if (token == null)
                throw new WebSocketTokenIsNullException();
            if (lobbyId == null)
                throw new WebSocketLobbyIdIsNullException();

            Long userId = getUserIdByJwtFromAuthService(token); // TODO: extract from token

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

    private Long getUserIdByJwtFromAuthService(String jwt) {
        Long userId = authClient.getUserIdFromJwt(jwt).getBody().userId();
        if (userId == null)
            throw new ResourceNotFoundByIdException("User ID", userId);
        log.info("[GAME] got User ID ({}) from Auth service", userId);

        return userId;
    }
}