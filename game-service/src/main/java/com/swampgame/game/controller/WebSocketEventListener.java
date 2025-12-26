package com.swampgame.game.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

@Controller
@Slf4j
public class WebSocketEventListener {
    
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        log.info("New WebSocket connection: {}", event.getMessage());
    }
    
    @EventListener
    public void handleWebSocketSubscribeListener(SessionSubscribeEvent event) {
        log.info("Client subscribed: {}", event.getMessage());
    }
    
    @EventListener 
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        log.info("Client disconnected: {}", event.getSessionId());
    }
}