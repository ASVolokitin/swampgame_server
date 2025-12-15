package com.swampgame.game.service;

import com.swampgame.common.dto.user.UserDto;
import com.swampgame.common.exception.ResourceNotFoundByIdException;
import com.swampgame.game.api.dto.request.CreateLobbyRequest;
import com.swampgame.game.api.dto.request.JoinLobbyRequest;
import com.swampgame.game.domain.entity.Lobby;
import com.swampgame.game.domain.entity.LobbyPass;
import com.swampgame.game.domain.entity.LobbyPassId;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.exception.InvalidLobbyPasswordException;
import com.swampgame.game.exception.LobbyNotFoundByIdException;
import com.swampgame.game.exception.LobbyPasswordNotSetException;
import com.swampgame.game.feign.IUserClient;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyEvent;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyState;
import com.swampgame.game.repository.LobbyPassRepository;
import com.swampgame.game.repository.LobbyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class LobbyService {

    private final LobbyRepository lobbyRepository;
    private final LobbyPassRepository lobbyPassRepository;
    private final IUserClient userClient;
    private final LobbyCacheService lobbyCacheService;
    private final StateMachineFactory<LobbyState, LobbyEvent> lobbyStateMachineFactory;
    private final Map<Long, Lobby> activeLobbies = new ConcurrentHashMap<>();

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public Long createLobby(CreateLobbyRequest request) {

        UserDto user = (UserDto) userClient.getUserById(request.hostUserId()).getBody();
        if (user == null)
            throw new ResourceNotFoundByIdException("User", request.hostUserId());

        Lobby lobby = new Lobby();
        lobby.setName(request.name());
        lobby.setMoveTimeout(request.moveTimeout());
        lobby.setCapacity(request.capacity());
        lobby.setHostUserId(user.getId());
        lobby.setIsPrivate(request.isPrivate());
        
        Lobby savedLobby = lobbyRepository.save(lobby);

        createLobbyCache(savedLobby);

        if (savedLobby.getIsPrivate())
            saveLobbyPassword(savedLobby, request.password());

        return savedLobby.getId();
    }

    private void saveLobbyPassword(Lobby lobby, String rawPassword) {

        String passHash = encoder.encode(rawPassword);
        LobbyPass lobbyPass = new LobbyPass(new LobbyPassId(lobby.getId(), passHash));
        lobbyPassRepository.save(lobbyPass);
    }

    private StateMachine<LobbyState, LobbyEvent> createLobbyStateMachine(Lobby lobby) {
        StateMachine<LobbyState, LobbyEvent> lobbyStateMachine = lobbyStateMachineFactory.getStateMachine(lobby.getId().toString());
        activeLobbies.put(lobby.getId(), lobby);
        
        return lobbyStateMachine;
    }

    private LobbyCache createLobbyCache(Lobby lobby) {
        LobbyCache lobbyCache = new LobbyCache(lobby.getId(), createLobbyStateMachine(lobby));
        lobbyCacheService.put(lobby.getId(), lobbyCache);

        return lobbyCache;
    }

    public Lobby getLobbyById(Long id) {
        return lobbyRepository.findById(id)
                .orElseThrow(() -> new LobbyNotFoundByIdException(id));
    }

    public Long joinLobby(JoinLobbyRequest request) {
        Lobby lobby = lobbyRepository.findById(request.lobbyId())
                .orElseThrow(() -> new LobbyNotFoundByIdException(request.lobbyId()));

        LobbyCache lobbyCache = lobbyCacheService.get(request.lobbyId());
        if (lobbyCache == null) {
            lobbyCache = createLobbyCache(lobby);
        }

        if (lobby.getIsPrivate()) {
            LobbyPass pass = lobbyPassRepository.findByLobbyId(lobby.getId())
                    .orElseThrow(() -> new LobbyPasswordNotSetException(lobby.getId()));
            if (!encoder.matches(request.password(), pass.getId().getLobbyHash())) {
                throw new InvalidLobbyPasswordException();
            }
        }

        lobbyCache.addPlayer(request.userId(), lobby.getCapacity());
        lobbyCacheService.put(lobby.getId(), lobbyCache);
        return lobby.getId();
    }

    public void leaveLobby(Long lobbyId, Long userId) {

        LobbyCache cache = Optional.ofNullable(lobbyCacheService.get(lobbyId))
                .orElseThrow(() -> new LobbyNotFoundByIdException(lobbyId));

        cache.removePlayer(userId);

        if (cache.getPlayerIds().isEmpty()) {
            lobbyCacheService.remove(lobbyId);
        } else {
            lobbyCacheService.put(lobbyId, cache);
        }
    }
}
