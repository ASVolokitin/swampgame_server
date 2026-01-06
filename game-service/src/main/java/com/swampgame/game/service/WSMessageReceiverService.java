package com.swampgame.game.service;

import com.swampgame.game.api.dto.request.ChooseCardRequest;
import com.swampgame.game.component.WebSocketSessionRegistry;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.domain.model.WebSocketSessionContext;
import com.swampgame.game.exception.LobbyCacheNotFoundByIdException;
import com.swampgame.game.exception.PlayerDoesNotOwnThisCardException;
import com.swampgame.game.exception.PlayerNotInLobbyException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WSMessageReceiverService {

    private final LobbyCacheService lobbyCacheService;
    private final WSMessageSenderService senderService;
    private final WebSocketSessionRegistry sessionRegistry;

    @MessageMapping("/lobby/{lobbyId}/selectCard")
    @SendToUser("/queue/private")
    public void processChosenCard(
            @DestinationVariable Long lobbyId,
            @Payload ChooseCardRequest request,
            SimpMessageHeaderAccessor accessor,
            Principal principal) {

        String sessionId = accessor.getSessionId();
        LobbyCache cache = lobbyCacheService.get(request.lobbyId());

        WebSocketSessionContext context = sessionRegistry.getContext(accessor.getUser().getName());
        log.info("[WS RECEIVER] Got message from session {} (player {} from lobby {})", sessionId, context.userId(),
                context.lobbyId());

        senderService.sendPrivateMessage(principal.getName(), "Got your message");

        if (cache == null)
            throw new LobbyCacheNotFoundByIdException(lobbyId);
        try {
            cache.selectCard(request.userId(), request.chosenCard());
        } catch (PlayerNotInLobbyException e) {
            log.info("[WS RECEIVER] Player not in a lobby");
            throw e;
        } catch (PlayerDoesNotOwnThisCardException e) {
            log.info("[WS RECEIVER] Player does not own this card");
            throw e;
        }
        
        lobbyCacheService.put(lobbyId, cache);
        log.info(String.format("[WS RECEIVER] Player %s chose card", request.userId()) +
                request.chosenCard().toString());
    }
}
