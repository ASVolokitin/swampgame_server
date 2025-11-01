package com.swampgame.lobby.repository;

import java.util.List;
import java.util.Optional;

import com.swampgame.common.model.Lobby;

public interface LobbyRepository {
    public Long save(Lobby lobby);
    public List<Lobby> findAll();
    public Optional<Lobby> findById(Long id);
    public Long deleteById(Long userId, Long id);

}
