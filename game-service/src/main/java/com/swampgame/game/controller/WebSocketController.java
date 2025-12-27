package com.swampgame.game.controller;

import com.swampgame.game.domain.model.PrivateMessage;
import com.swampgame.game.service.WSMessageSenderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {
    
    private final WSMessageSenderService messageSenderService;
    
    @MessageMapping("/private-message")
    public void sendPrivateMessage(PrivateMessage msg) {
        log.info("Received private message: {}", msg);
        messageSenderService.sendPrivateMessage(msg);
    }
}