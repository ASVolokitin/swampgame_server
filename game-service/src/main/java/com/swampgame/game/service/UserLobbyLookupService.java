package com.swampgame.game.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.swampgame.game.domain.model.LobbyCache;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserLobbyLookupService {

  private final LobbyCacheService lobbyCacheService;

  /**
   * FIXME
   * scans all lobby caches to find user's lobby
   */
  public Optional<Long> findLobbyIdByUserId(Long userId) {
    return lobbyCacheService.getAll().stream()
        .filter(cache -> cache.containsPlayer(userId))
        .map(LobbyCache::getLobbyId)
        .findFirst();
  }
}
