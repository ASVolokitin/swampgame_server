package com.swampgame.game.repository;

import com.swampgame.game.domain.entity.LobbyPass;
import com.swampgame.game.domain.entity.LobbyPassId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LobbyPassRepository extends JpaRepository<LobbyPass, LobbyPassId> {

    Optional<LobbyPass> findById_LobbyId(Long lobbyId);
    
}
