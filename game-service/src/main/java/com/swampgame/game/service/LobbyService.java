package com.swampgame.game.service;

import com.hazelcast.core.HazelcastInstance;
import com.swampgame.common.dto.user.UserDto;
import com.swampgame.common.exception.ResourceNotFoundByIdException;
import com.swampgame.game.api.dto.request.CreateLobbyRequest;
import com.swampgame.game.api.dto.request.JoinLobbyRequest;
import com.swampgame.game.domain.entity.Lobby;
import com.swampgame.game.domain.entity.LobbyPass;
import com.swampgame.game.exception.LobbyNotFoundByIdException;
import com.swampgame.game.feign.IUserClient;
import com.swampgame.game.repository.LobbyPassRepository;
import com.swampgame.game.repository.LobbyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LobbyService {

    private final LobbyRepository lobbyRepository;
    private final LobbyPassRepository lobbyPassRepository;
    private final IUserClient userClient;
    private final HazelcastInstance hazelcastInstance;
    
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    public Long createLobby(CreateLobbyRequest request) {

        UserDto user = (UserDto) userClient.getUserById(request.hostUserId()).getBody();
        if (user == null) throw new ResourceNotFoundByIdException("User", request.hostUserId());

        Lobby lobby = new Lobby();
        lobby.setName(request.name());
        lobby.setMoveTimeout(request.moveTimeout());
        lobby.setCapacity(request.capacity());
        lobby.setHostUserId(user.getId());
        lobby.setIsPrivate(request.isPrivate());
        
        Long lobbyId = lobbyRepository.save(lobby).getId();

        if (lobby.getIsPrivate()) saveLobbyPassword(lobby, request.password());

        return lobbyId;
    }

    private void saveLobbyPassword(Lobby lobby, String rawPassword) {

        String lobbyHash = encoder.encode(rawPassword);
        LobbyPass lobbyPass = new LobbyPass(lobbyHash, lobby);
        lobbyPassRepository.save(lobbyPass);
    }

    public Lobby getLobbyById(Long id) {
        return lobbyRepository.findById(id)
        .orElseThrow(() -> new LobbyNotFoundByIdException(id));
    }

    public Long joinLobby(JoinLobbyRequest request) {
        return -1L;
    }
}
