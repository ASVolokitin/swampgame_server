package com.swampgame.game.service;

import com.swampgame.game.api.dto.request.ChooseCardRequest;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.exception.LobbyCacheNotFoundByIdException;
import com.swampgame.game.exception.PlayerDoesNotOwnThisCardException;
import com.swampgame.game.exception.PlayerNotInLobbyException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WSMessageReceiverService {

    private final LobbyCacheService lobbyCacheService;

    @MessageMapping("/lobby/{lobbyId}/selectCard")
    @SendTo("/topic/lobby/{lobbyId}")
    public void processChosenCard(
            @DestinationVariable Long lobbyId,
            @Payload ChooseCardRequest request) {

        LobbyCache cache = lobbyCacheService.get(request.lobbyId());
        if (cache == null) throw new LobbyCacheNotFoundByIdException(lobbyId);
        try {
            cache.selectCard(request.userId(), request.chosenCard());
        } catch (PlayerNotInLobbyException e) {
            log.info("Player not in a lobby");
            throw e;
        } catch (PlayerDoesNotOwnThisCardException e) {
            log.info("Player does not own this card");
            throw e;
        }
        
        lobbyCacheService.put(lobbyId, cache);
        log.info(String.format("Player %s chose card", request.userId()) +
                request.chosenCard().toString());
    }
}
