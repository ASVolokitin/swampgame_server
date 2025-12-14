package com.swampgame.game.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.swampgame.game.api.dto.request.CreateLobbyRequest;
import com.swampgame.game.api.dto.request.JoinLobbyRequest;
import com.swampgame.game.api.dto.request.LeaveLobbyRequest;
import com.swampgame.game.service.LobbyService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/lobbies")
public class LobbyController {

    private final LobbyService lobbyService;

    @GetMapping(path = "/")
    public ResponseEntity<?> getAllLobbies() {
        return new ResponseEntity<>("All lobbies list", HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getLobbyById(@PathVariable Long id) {
        return new ResponseEntity<>(lobbyService.getLobbyById(id), HttpStatus.OK); // TODO: toLobbyDto
    }

    @PostMapping(path = "/create")
    public ResponseEntity<?> createLobby(CreateLobbyRequest request) {
        Long lobbyId = lobbyService.createLobby(request);
        return new ResponseEntity<>(String.format("Created new lobby with id %d", lobbyId), HttpStatus.OK);
    }

    @PostMapping(path = "/join")
    public ResponseEntity<?> joinLobby(JoinLobbyRequest request) {
        lobbyService.joinLobby(request);
        return new ResponseEntity<>(String.format("User %d joined the lobby %d", request.userId(), request.lobbyId()),
                HttpStatus.OK);
    }

    @PostMapping("/leave")
    public ResponseEntity<?> leaveLobby(LeaveLobbyRequest request) {
        lobbyService.leaveLobby(request.lobbyId(), request.userId());
        return new ResponseEntity<>(String.format("User %d left the lobby %d", request.userId(), request.lobbyId()),
                HttpStatus.OK);
}

}
