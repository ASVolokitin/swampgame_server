package com.swampgame.game.controller;

import com.swampgame.common.exception.ResourceNotFoundByIdException;
import com.swampgame.game.component.WebSocketSessionRegistry;
import com.swampgame.game.domain.model.WebSocketGameSessionContext;
import com.swampgame.game.exception.WebSocketArgumentIsNullException;
import com.swampgame.game.feign.IAuthClient;
import com.swampgame.game.service.LobbyCacheService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.AbstractSubProtocolEvent;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.HashMap;
import java.util.Map;

@Controller
@Slf4j
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final WebSocketSessionRegistry sessionRegistry;
    private final IAuthClient authClient;
    private final LobbyCacheService lobbyCacheService;

    private final HashMap<String, Boolean> anonimousTopics = new HashMap<>();

    @PostConstruct
    public void initAnonimousTopics() {
        anonimousTopics.put("/topic/lobbies", true);
    }

    @EventListener
    public void handleConnect(SessionConnectedEvent event) {
        // log.info("New WS connection event: {}", event.getMessage());

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        GenericMessage<?> genericMessage = (GenericMessage<?>) accessor.toMap().get("simpConnectMessage");
        Map<String, Object> sessionAttributes = (Map<String, Object>) genericMessage.getHeaders()
                .get("simpSessionAttributes");
        // genericMessage.getHeaders()
        // .get("simpSessionAttributes");

        if (sessionAttributes == null)
            throw new WebSocketArgumentIsNullException("session attributes");

        // Long userId = Long.parseLong(sessionAttributes.get("userId").toString());
        // Long lobbyId = Long.parseLong(sessionAttributes.get("lobbyId").toString());
        String jwt = sessionAttributes.get("jwt").toString();
        String httpSessionId = accessor.getUser().getName();

        System.out.println("=== WebSocket Connected ===");
        // System.out.println("User ID: " + userId);
        // System.out.println("Lobby ID: " + lobbyId);
        System.out.println("Session ID: " + httpSessionId);
        System.out.println("JWT Token: " + jwt);
        System.out.println("===========================");

    }

    @EventListener
    public void handleDisonnect(SessionDisconnectEvent event) {
        log.info("[WS EVENT LISTENER] New disconnection event: {}", event.getMessage());
        sessionRegistry.remove(event.getSessionId());

    }

    @EventListener
    public void handleWebSocketSubscribeListener(SessionSubscribeEvent event) {
        log.info("[WS EVENT LISTENER] New subsctibtion event: {}", event.getMessage());

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String topic = event.getMessage().getHeaders().get("simpDestination").toString();

        if (!anonimousTopics.containsKey(topic) || anonimousTopics.get(topic) != true) {
            String jwt = getJwtFromMessage(event);
            Long userId = getUserIdByJwtFromAuthService(jwt);
            Long lobbyId = lobbyCacheService.findLobbyIdByUserId(userId);

            WebSocketGameSessionContext context = new WebSocketGameSessionContext(accessor.getUser().getName(), userId,
                    lobbyId);
            sessionRegistry.register(context);
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        log.info("[WS EVENT LISTENER] Client disconnected: {}", event.getSessionId());
    }

    private Long getUserIdByJwtFromAuthService(String jwt) {
        Long userId = authClient.getUserIdFromJwt(jwt).getBody().userId();
        if (userId == null)
            throw new ResourceNotFoundByIdException("User ID", userId);
        log.info("[GAME] got User ID ({}) from Auth service", userId);

        return userId;
    }

    private String getJwtFromMessage(AbstractSubProtocolEvent event) {
        Map<String, Object> sessionAttributes = (Map<String, Object>) event.getMessage().getHeaders()
                .get("simpSessionAttributes");
        if (sessionAttributes == null)
            throw new WebSocketArgumentIsNullException("session attributes");
        return sessionAttributes.get("jwt").toString();
    }
}