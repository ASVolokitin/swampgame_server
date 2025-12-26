package com.swampgame.game.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.swampgame.game.api.dto.request.CreateLobbyRequest;
import com.swampgame.game.api.dto.request.JoinLobbyRequest;
import com.swampgame.game.api.dto.request.LeaveLobbyRequest;
import com.swampgame.game.api.dto.request.StartGameRequest;
import com.swampgame.game.api.dto.response.CreateLobbyResponse;
import com.swampgame.game.api.dto.response.JoinLobbyResponse;
import com.swampgame.game.api.dto.response.StartGameResponse;
import com.swampgame.game.service.LobbyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/lobbies")
public class LobbyController {

    private final LobbyService lobbyService;

    @GetMapping(path = "/")
    public ResponseEntity<?> getAllLobbies() {
        return new ResponseEntity<>(lobbyService.getAllLobbies(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getLobbyById(@PathVariable Long id) {
        return new ResponseEntity<>(lobbyService.getLobbyById(id), HttpStatus.OK); // TODO: toLobbyDto
    }

    @GetMapping("/cache/{lobbyId}")
    public ResponseEntity<?> getLobbyСacheById(@PathVariable Long lobbyId) {
        return new ResponseEntity<>(lobbyService.getLobbyCacheByLobbyId(lobbyId), HttpStatus.OK);
    }

    @PostMapping(path = "/create")
    public ResponseEntity<?> createLobby(@Valid @RequestBody CreateLobbyRequest request) {
        CreateLobbyResponse response = lobbyService.createLobby(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(path = "/join")
    public ResponseEntity<?> joinLobby(@Valid @RequestBody JoinLobbyRequest request) {
        JoinLobbyResponse response = lobbyService.joinLobby(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/leave")
    public ResponseEntity<?> leaveLobby(@Valid @RequestBody LeaveLobbyRequest request) {
        lobbyService.leaveLobby(request.lobbyId(), request.userId());
        return new ResponseEntity<>(String.format("User %d left the lobby %d", request.userId(), request.lobbyId()),
                HttpStatus.OK);
    }

    @PostMapping("/start")
    public ResponseEntity<?> startGame(@Valid @RequestBody StartGameRequest request) {
        StartGameResponse response = lobbyService.startGame(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
