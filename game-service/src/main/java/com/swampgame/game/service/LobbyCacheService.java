package com.swampgame.game.service;

import com.hazelcast.config.IndexType;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import com.hazelcast.query.Predicates;
import com.swampgame.game.domain.entity.LobbyCache;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@RequiredArgsConstructor
public class LobbyCacheService {

    private final HazelcastInstance hazelcastInstance;
    private IMap<Long, LobbyCache> lobbyCacheMap;

    @PostConstruct
    public void init() {
        lobbyCacheMap = hazelcastInstance.getMap("lobbies");
        lobbyCacheMap.addIndex(IndexType.HASH, "hostUserId");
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
    
}
