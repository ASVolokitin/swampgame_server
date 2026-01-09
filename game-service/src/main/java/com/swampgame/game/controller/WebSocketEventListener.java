package com.swampgame.game.controller;

import com.swampgame.game.component.WebSocketSessionRegistry;
import com.swampgame.game.domain.model.WebSocketSessionContext;
import com.swampgame.game.exception.WebSocketArgumentIsNullException;
import com.swampgame.game.service.WSMessageSenderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.Map;


@Controller
@Slf4j
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final WebSocketSessionRegistry sessionRegistry;
    private final WSMessageSenderService senderService;

    @EventListener
    public void handleConnect(SessionConnectedEvent event) {
        // log.info("New WS connection event: {}", event.getMessage());

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        GenericMessage<?> genericMessage = (GenericMessage<?>) accessor.toMap().get("simpConnectMessage");
        Map<String, Object> sessionAttributes = (Map<String, Object>) genericMessage.getHeaders().get("simpSessionAttributes");

        if (sessionAttributes == null) 
            throw new WebSocketArgumentIsNullException("session attributes");

        Long userId = Long.parseLong(sessionAttributes.get("userId").toString());
        Long lobbyId = Long.parseLong(sessionAttributes.get("lobbyId").toString());
        String jwt  = sessionAttributes.get("jwt").toString();
        String httpSessionId = accessor.getUser().getName();

        System.out.println("=== WebSocket Connected ===");
        System.out.println("User ID: " + userId);
        System.out.println("Lobby ID: " + lobbyId);
        System.out.println("Session ID: " + httpSessionId);
        System.out.println("JWT Token: " + jwt);
        System.out.println("===========================");


        WebSocketSessionContext context = new WebSocketSessionContext(httpSessionId, userId, lobbyId);
        sessionRegistry.register(context);

        senderService.sendPrivateMessageToTargetSet(null, httpSessionId);

    }

    @EventListener
    public void handleDisonnect(SessionDisconnectEvent event) {
        log.info("[WS EVENT LISTENER] New disconnection event: {}", event.getMessage());
        sessionRegistry.remove(event.getSessionId());

    }

    @EventListener
    public void handleWebSocketSubscribeListener(SessionSubscribeEvent event) {
        log.info("[WS EVENT LISTENER] New subsctibtion event: {}", event.getMessage());
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        log.info("[WS EVENT LISTENER] Client disconnected: {}", event.getSessionId());
    }
}