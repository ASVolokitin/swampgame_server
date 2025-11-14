package com.swampgame.lobby.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.swampgame.common.model.Lobby;

public class InMemoryLobbyRepository implements LobbyRepository {

    private Map<Long, Lobby> storage = new ConcurrentHashMap<>();
    private AtomicLong idCounter = new AtomicLong(1);

    @Override
    public Long save(Lobby lobby) {
        if (lobby.id() == null) {
            Long id = idCounter.getAndIncrement();
            storage.put(idCounter.getAndIncrement(), lobby);
            return id;
        }
        storage.put(lobby.id(), lobby);
        return lobby.id();
    }

    @Override
    public List<Lobby> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Lobby> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Long deleteById(Long userId, Long id) {
        return -1L;
    }
    
}
