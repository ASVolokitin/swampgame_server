package com.swampgame.game.component;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class StompChannelInterceptor implements ChannelInterceptor {
    
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            // Получаем параметры из заголовков CONNECT
            String userId = accessor.getFirstNativeHeader("userId");
            String token = accessor.getFirstNativeHeader("token");
            String customHeader = accessor.getFirstNativeHeader("custom-header");
            
            // Получаем sessionId
            String sessionId = accessor.getSessionId();
            
            System.out.println("CONNECT received:");
            System.out.println("  - Session ID: " + sessionId);
            System.out.println("  - User ID: " + userId);
            System.out.println("  - Token: " + token);
            System.out.println("  - Custom Header: " + customHeader);
            
            // Сохраняем в атрибуты сессии для дальнейшего использования
            Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
            if (sessionAttributes != null) {
                sessionAttributes.put("userId", userId);
                sessionAttributes.put("token", token);
                sessionAttributes.put("sessionId", sessionId);
            }
            
            // Устанавливаем Principal (пользователя)
            accessor.setUser(() -> userId != null ? userId : "anonymous");
        }
        
        return message;
    }
}