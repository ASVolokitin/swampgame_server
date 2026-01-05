package com.swampgame.game.component;

import com.swampgame.game.domain.model.LobbyUserKey;
import com.swampgame.game.domain.model.WebSocketSessionContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class WebSocketSessionRegistry {

    private final Map<String, WebSocketSessionContext> sessionsById = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> sessionsByLobby = new ConcurrentHashMap<>();
    private final Map<LobbyUserKey, Set<String>> sessionsByLobbyAndUser = new ConcurrentHashMap<>();

    public void register(WebSocketSessionContext context) {

        sessionsById.put(context.sessionId(), context);

        sessionsByLobby.computeIfAbsent(context.sessionId(),
                k -> ConcurrentHashMap.newKeySet())
                .add(context.sessionId());

        sessionsByLobbyAndUser
                .computeIfAbsent(new LobbyUserKey(context.lobbyId(), context.userId()),
                        k -> ConcurrentHashMap.newKeySet())
                .add(context.sessionId());
    }

    public boolean remove(String sessionId) {

        WebSocketSessionContext context = sessionsById.remove(sessionId);
        if (context == null)
            return false;

        sessionsByLobby.getOrDefault(context.lobbyId(), Set.of()).remove(sessionId);

        sessionsByLobbyAndUser.getOrDefault(new LobbyUserKey(context.lobbyId(), context.userId()), Set.of())
                .remove(sessionId);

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
