package com.swampgame.game.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.swampgame.game.service.UserLobbyLookupService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api")
public class MeController {

  private final UserLobbyLookupService lookupService;

  @GetMapping("/me/state")
  public Map<String, Object> getMyState(@RequestHeader("X-User-Id") Long userId) {
    System.out.println("me id: " + userId);
    Optional<Long> lobbyId = lookupService.findLobbyIdByUserId(userId);

    if (lobbyId.isPresent()) {
      return Map.of(
          "status", "in_lobby",
          "lobbyId", lobbyId.get());
    }

    return Map.of("status", "idle");
  }
}
