package com.swampgame.game.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GameService {

    private final LobbyService lobbyService;

    public boolean startGame() {
        return false;
    }

    public boolean finishGame() {
        return false;
    }

    
}
