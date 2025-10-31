package com.swampgame.lobby.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/lobbies")
public class LobbyController {

    @GetMapping(path = "/")
    public ResponseEntity<?> getAllLobbies() {
        return new ResponseEntity<>("All lobbies list", HttpStatus.OK);
    }


}
