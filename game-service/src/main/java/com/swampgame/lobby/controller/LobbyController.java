package com.swampgame.lobby.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.swampgame.lobby.dto.request.CreateLobbyRequest;
import com.swampgame.lobby.service.LobbyService;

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

    @PostMapping(path = "/create")
    public ResponseEntity<?> createLobby(CreateLobbyRequest request) {
        lobbyService.createLobby(request);
        return new ResponseEntity<>("Created new lobby", HttpStatus.OK);
    }


}
