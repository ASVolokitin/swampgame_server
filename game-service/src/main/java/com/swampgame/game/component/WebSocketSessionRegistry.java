package com.swampgame.game.component;

import com.swampgame.game.domain.model.LobbyUserKey;
import com.swampgame.game.domain.model.WebSocketSessionContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebSocketSessionRegistry {

    private final Map<String, WebSocketSessionContext> sessionsById = new ConcurrentHashMap<>();
    private final Map<Long, Set<String>> sessionsByLobby = new ConcurrentHashMap<>();
    private final Map<LobbyUserKey, Set<String>> sessionsByLobbyAndUser = new ConcurrentHashMap<>();

    public void register(WebSocketSessionContext context) {

        log.info("[WS REGISTRY] Registering new session {} for user with id {} from lobby {}", context.httpSessionId(),
                context.userId(), context.lobbyId());

        sessionsById.put(context.httpSessionId(), context);

        sessionsByLobby.computeIfAbsent(context.lobbyId(),
                k -> ConcurrentHashMap.newKeySet())
                .add(context.httpSessionId());

        sessionsByLobbyAndUser
                .computeIfAbsent(new LobbyUserKey(context.lobbyId(), context.userId()),
                        k -> ConcurrentHashMap.newKeySet())
                .add(context.httpSessionId());

        log.info("[WS REGISTRY] Registered new session {} sucessfully", context.httpSessionId());
    }

    public boolean remove(String sessionId) {

        log.info("[WS REGISTRY] Removing session {}", sessionId);

        WebSocketSessionContext context = sessionsById.remove(sessionId);
        if (context == null) {
            log.info("[WS REGISTRY] Could not find WS session context with id {}", sessionId);
            return false;
        }

        Set<String> lobbySessionsSet = sessionsByLobby.get(context.lobbyId());
        if (lobbySessionsSet != null) {
            lobbySessionsSet.remove(sessionId);
            if (lobbySessionsSet.isEmpty()) {
                sessionsByLobby.remove(context.lobbyId());
            }
        }

        LobbyUserKey key = new LobbyUserKey(context.lobbyId(), context.userId());

        Set<String> lobbyUserSessionsSet = sessionsByLobbyAndUser.get(key);
        if (lobbyUserSessionsSet != null) {
            lobbyUserSessionsSet.remove(sessionId);

            if (lobbyUserSessionsSet.isEmpty()) {
                sessionsByLobbyAndUser.remove(key);
            }
        }

        log.info("[WS REGISTRY] Removed session {} sucessfully", sessionId);

        return true;
    }

    public WebSocketSessionContext getContext(String sessionId) {
        return sessionsById.get(sessionId);
    }

    public Set<String> getSessionsByLobbyId(Long lobbyId) {
        return sessionsByLobby.getOrDefault(lobbyId, Set.of());
    }

    public Set<String> getSessionsByLobbyAndUser(Long lobbyId, Long userId) {
        return sessionsByLobbyAndUser.getOrDefault(new LobbyUserKey(lobbyId, userId), Set.of());
    }
}
