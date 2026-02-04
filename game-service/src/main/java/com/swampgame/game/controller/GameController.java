package com.swampgame.game.controller;

import com.swampgame.game.api.dto.request.SwapCardsRequest;
import com.swampgame.game.service.GameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/games")
public class GameController {

    private final GameService gameService;
    
    @PostMapping("/swap")
    public ResponseEntity<?> swapCards(@Valid @RequestBody SwapCardsRequest request) {
        gameService.swapCards(request.lobbyId());
        return new ResponseEntity<>(String.format("Swapped cards in lobby %d", request.lobbyId()), HttpStatus.OK);
    }
}
