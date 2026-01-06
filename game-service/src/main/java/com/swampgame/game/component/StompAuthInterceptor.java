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

        log.info("Simp message type: " + message.getHeaders().get("simpMessageType"));

        if (message.getHeaders().get("simpMessageType") == SimpMessageType.CONNECT) {
            log.info("[WS INTERCEPTOR]: new connection registered");

            String jwt = accessor.getFirstNativeHeader("jwt");
            String lobbyIdString = accessor.getFirstNativeHeader("lobbyId");

            if (jwt == null)
                throw new WebSocketTokenIsNullException();
            if (lobbyIdString == "")
                throw new WebSocketLobbyIdIsNullException();

            // Long lobbyId = Long.parseLong(lobbyIdString);

            // if (!lobbyCacheService.contains(lobbyId)) {
            //     log.warn("Lobby with id {} does not exist", lobbyId);
            //     throw new LobbyCacheNotFoundByIdException(lobbyId);
            // }

            // if (!lobbyCacheService.get(lobbyId).containsPlayer(userId)) {
            //     log.warn("Player with id {} is not in lobby with id {}", userId, lobbyId);
            //     throw new PlayerNotInLobbyException(userId, lobbyId);
            // }

            Long userId = getUserIdByJwtFromAuthService(jwt);
            Long lobbyId = lobbyCacheService.findLobbyIdByUserId(userId);

            if (lobbyId == null) {
                log.warn("Player with id {} is not in a lobby", userId);
            }

            accessor.getSessionAttributes().put("userId", userId);
            accessor.getSessionAttributes().put("lobbyId", lobbyId);
            accessor.getSessionAttributes().put("jwt", jwt);

        }

        else if (message.getHeaders().get("simpMessageType") == SimpMessageType.MESSAGE) {
            log.info("[WS INTERCEPTOR]: new message registered");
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