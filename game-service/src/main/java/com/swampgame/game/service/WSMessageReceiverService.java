package com.swampgame.game.service;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;

public class WSMessageReceiverService {

    @MessageMapping("/lobby/{lobbyId}/selectCard")
    public void processPlayerSelectedCard(@DestinationVariable String lobbyId) {
        
    }
    
}
