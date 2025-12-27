package com.swampgame.game.controller;

import com.swampgame.game.component.WebSocketSessionHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Controller
@Slf4j
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final WebSocketSessionHandler sessionHandler;

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        log.info("New WebSocket connection: {}", event.getMessage());
        StompHeaderAccessor headers = StompHeaderAccessor.wrap(event.getMessage());

        String userId = extractValueFromMessageString(event.getMessage().toString(), "userId");
        String sessionId = headers.getSessionId();
        sessionHandler.registerUser(userId, sessionId);

        System.out.println("=== WebSocket Connected ===");
        System.out.println("User ID: " + userId);
        System.out.println("Session ID: " + sessionId);
        System.out.println("===========================");

    }

    public String extractValueFromMessageString(String messageStr, String key) {
        Pattern pattern = Pattern.compile(key + "=\\[([^\\]]+)\\]");
        Matcher matcher = pattern.matcher(messageStr);
        return matcher.find() ? matcher.group(1) : null;
    }

    @EventListener
    public void handleWebSocketSubscribeListener(SessionSubscribeEvent event) {
        log.info("New subsctiption", event.getMessage());
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        log.info("Client disconnected: {}", event.getSessionId());
        sessionHandler.removeSession(event.getSessionId());
    }
}