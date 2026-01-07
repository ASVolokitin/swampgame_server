package com.swampgame.game.service;

import java.util.Collection;

import org.springframework.stereotype.Service;

import com.hazelcast.config.IndexType;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import com.hazelcast.query.Predicates;
import com.swampgame.game.domain.model.LobbyCache;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class LobbyCacheService {

    private final HazelcastInstance hazelcastInstance;
    private IMap<Long, LobbyCache> lobbyCacheMap;

    @PostConstruct
    public void init() {
        lobbyCacheMap = hazelcastInstance.getMap("lobbies");
        lobbyCacheMap.addIndex(IndexType.HASH, "hostUserId");

        try {
            lobbyCacheMap = hazelcastInstance.getMap("lobbies");
            try {
                lobbyCacheMap.addIndex(IndexType.HASH, "hostUserId");
                log.info("Index added successfully");
            } catch (Exception e) {
                log.warn("Failed to add index: {}", e.getMessage());
            }

        } catch (Exception e) {
            log.error("Failed to initialize cache service: {}", e.getMessage(), e);
        }
    }

    public LobbyCache get(Long id) {
        return lobbyCacheMap.get(id);
    }

    public void put(Long id, LobbyCache lobbyCache) {
        lobbyCacheMap.set(id, lobbyCache);
    }

    public boolean contains(Long id) {
        return lobbyCacheMap.containsKey(id);
    }

    public void remove(Long id) {
        lobbyCacheMap.delete(id);
    }

    public Collection<LobbyCache> findByHostUserId(Long hostId) {
        return lobbyCacheMap.values(Predicates.equal("hostUserId", hostId));
    }

    public Collection<LobbyCache> getAll() {
        return lobbyCacheMap.values();
    }

    public Long findLobbyIdByUserId(Long userId) {
        if (userId == null) {
            log.warn("Player id is NULL");
            return null;
        }

        Collection<LobbyCache> allLobbies = getAll();
        log.info("Starting search ({} lobbies)", allLobbies.size());
        for (LobbyCache lobby : allLobbies) {
            log.info("In loop");
            log.info("lobby {}", lobby.getLobbyId());
            if (lobby != null && lobby.containsPlayer(userId)) {
                log.debug("Found lobby {} for user {}", lobby.getLobbyId(), userId);
                return lobby.getLobbyId();
            }
        }
        log.warn("Lobby was not found for user with id = {}", userId);
        return null;
    }
}
