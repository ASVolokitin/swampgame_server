package com.swampgame.game.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class WebSocketSessionHandler {

    private final ConcurrentHashMap<String, String> userSessions = new ConcurrentHashMap<>();

    public void registerUser(String userId, String sessionId) {
        userSessions.put(userId, sessionId);
        log.info("User session id: " + sessionId);
    }

    public void removeSession(String sessionId) {
        userSessions.entrySet().removeIf(entry -> entry.getValue().equals(sessionId));
    }

    public String getSessionId(String userId) {
        return userSessions.get(userId);
    }
}