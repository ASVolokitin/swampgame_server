package com.swampgame.game.repository;

import com.swampgame.game.domain.entity.LobbyPass;
import com.swampgame.game.domain.entity.LobbyPassId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LobbyPassRepository extends JpaRepository<LobbyPass, LobbyPassId> {
    
}
