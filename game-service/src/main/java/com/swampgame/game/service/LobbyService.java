package com.swampgame.game.service;

import com.swampgame.common.dto.user.UserDto;
import com.swampgame.common.exception.ResourceNotFoundByIdException;
import com.swampgame.game.api.dto.request.CreateLobbyRequest;
import com.swampgame.game.api.dto.request.JoinLobbyRequest;
import com.swampgame.game.api.dto.request.StartGameRequest;
import com.swampgame.game.api.dto.response.CreateLobbyResponse;
import com.swampgame.game.api.dto.response.JoinLobbyResponse;
import com.swampgame.game.api.dto.response.StartGameResponse;
import com.swampgame.game.component.LobbyTaskManager;
import com.swampgame.game.domain.entity.Lobby;
import com.swampgame.game.domain.entity.LobbyPass;
import com.swampgame.game.domain.entity.LobbyPassId;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.domain.model.Player;
import com.swampgame.game.enums.LobbyAction;
import com.swampgame.game.exception.AbuseOfAuthorityException;
import com.swampgame.game.exception.GameAlreadyStartedException;
import com.swampgame.game.exception.InvalidLobbyPasswordException;
import com.swampgame.game.exception.LobbyCacheNotFoundByIdException;
import com.swampgame.game.exception.LobbyNotFoundByIdException;
import com.swampgame.game.exception.LobbyPasswordNotSetException;
import com.swampgame.game.exception.PlayerAlreadyInLobbyException;
import com.swampgame.game.exception.PlayerNotInLobbyException;
import com.swampgame.game.feign.IUserClient;
import com.swampgame.game.model.enums.state_machine.room_state_machine.LobbyState;
import com.swampgame.game.repository.LobbyPassRepository;
import com.swampgame.game.repository.LobbyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class LobbyService {

    private final LobbyRepository lobbyRepository;
    private final LobbyPassRepository lobbyPassRepository;
    private final IUserClient userClient;
    private final LobbyCacheService lobbyCacheService;
    private final GameService gameService;
    private final WSMessageSenderService wsNotificationService;
    private final LobbyTaskManager taskManager;

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private UserDto getUserFromUserService(Long userId) {
        UserDto user = (UserDto) userClient.getUserById(userId).getBody();
        if (user == null)
            throw new ResourceNotFoundByIdException("User", userId);
        log.info("[LOBBY] got User from User service");
        log.info(user.toString());

        return user;
    }

    public CreateLobbyResponse createLobby(CreateLobbyRequest request) {

        System.out.println(request.hostUserId());
        UserDto hostUser = getUserFromUserService(request.hostUserId());

        Long oldLobbyId = lobbyCacheService.findLobbyIdByUserId(request.hostUserId());
        if (oldLobbyId != null)
            throw new PlayerAlreadyInLobbyException(request.hostUserId(), oldLobbyId);

        Lobby lobby = new Lobby();
        log.info(request.name());
        lobby.setName(configureLobbyName(request.name(), hostUser));
        lobby.setMoveTimeout(request.moveTimeout());
        lobby.setCapacity(request.capacity());
        lobby.setHostUserId(hostUser.getId());
        lobby.setIsPrivate(request.isPrivate());

        Lobby savedLobby = lobbyRepository.save(lobby);

        createLobbyCache(savedLobby);

        if (savedLobby.getIsPrivate())
            saveLobbyPassword(savedLobby, request.password());

        CreateLobbyResponse response = new CreateLobbyResponse(lobby.getId(), getLobbyWebSocketTopic(savedLobby),
                String.format("[LOBBY] User %d created the lobby %d", hostUser.getId(), lobby.getId()),
                LobbyAction.LOBBY_CREATED);

        joinLobby(new JoinLobbyRequest(request.hostUserId(), lobby.getId(), request.password()));

        return response;
    }

    private void saveLobbyPassword(Lobby lobby, String rawPassword) {

        String passHash = encoder.encode(rawPassword);
        LobbyPass lobbyPass = new LobbyPass(new LobbyPassId(lobby.getId(), passHash));
        lobbyPassRepository.save(lobbyPass);
    }

    private String configureLobbyName(String passedLobbyName, UserDto user) {
        if (passedLobbyName != null && passedLobbyName != "")
            return passedLobbyName;
        else if (user.getUsername() == null || passedLobbyName == "")
            return "Room of " + user.getId();
        else
            return "Room of " + user.getUsername();
    }

    private LobbyCache createLobbyCache(Lobby lobby) {
        LobbyCache lobbyCache = new LobbyCache(lobby.getId(), lobby.getHostUserId(), lobby.getCapacity());
        lobbyCacheService.put(lobby.getId(), lobbyCache);

        return lobbyCache;
    }

    private String getLobbyWebSocketTopic(Lobby lobby) {
        return String.format("/topic/lobby/%d", lobby.getId());
    }

    public Lobby getLobbyById(Long id) {
        return lobbyRepository.findById(id)
                .orElseThrow(() -> new LobbyNotFoundByIdException(id));
    }

    public LobbyCache getLobbyCacheByLobbyId(Long lobbyId) {
        LobbyCache lobbyCache = lobbyCacheService.get(lobbyId);
        if (lobbyCache == null)
            throw new LobbyCacheNotFoundByIdException(lobbyId);
        return lobbyCache;
    }

    public List<Lobby> getAllLobbies() {
        return lobbyRepository.findAll();
    }

    public JoinLobbyResponse joinLobby(JoinLobbyRequest request) {

        UserDto user = getUserFromUserService(request.userId());

        Lobby lobby = lobbyRepository.findById(request.lobbyId())
                .orElseThrow(() -> new LobbyNotFoundByIdException(request.lobbyId()));

        LobbyCache lobbyCache = lobbyCacheService.get(request.lobbyId());
        if (lobbyCache == null)
            throw new LobbyCacheNotFoundByIdException(lobby.getId());

        if (lobbyCache.getLobbyState() != LobbyState.LS_WAITING_FOR_PLAYERS) {
            throw new GameAlreadyStartedException(request.lobbyId());
        }

        if (lobbyCache.containsPlayer(request.userId()))
            throw new PlayerAlreadyInLobbyException(user.getId(), lobby.getId());

        Long oldLobbyId = lobbyCacheService.findLobbyIdByUserId(request.userId());
        if (oldLobbyId != null)
            throw new PlayerAlreadyInLobbyException(request.userId(), oldLobbyId);

        if (lobby.getIsPrivate()) {
            LobbyPass pass = lobbyPassRepository.findById_LobbyId(lobby.getId())
                    .orElseThrow(() -> new LobbyPasswordNotSetException(lobby.getId()));
            if (!encoder.matches(request.password(), pass.getId().getLobbyHash())) {
                throw new InvalidLobbyPasswordException();
            }
        }

        Player player = new Player();
        player.setUserId(user.getId());
        player.setLobbyId(lobby.getId());
        player.setDisplayName(getDisplayName(user));
        player.setHost(lobby.getHostUserId() == user.getId());

        lobbyCache.addPlayer(player);
        lobbyCacheService.put(lobby.getId(), lobbyCache);

        JoinLobbyResponse response = new JoinLobbyResponse(lobby.getId(), getLobbyWebSocketTopic(lobby),
                String.format("User %d joined the lobby %d", request.userId(), request.lobbyId()),
                LobbyAction.PLAYER_JOINED);

        wsNotificationService.notifyPlayerJoinedLobby(player, lobby.getId());

        return response;
    }

    public void leaveLobby(Long lobbyId, Long userId) {

        LobbyCache cache = Optional.ofNullable(lobbyCacheService.get(lobbyId))
                .orElseThrow(() -> new LobbyNotFoundByIdException(lobbyId));

        Player player = cache.getPlayerByUserId(userId);
        if (player == null)
            throw new PlayerNotInLobbyException(userId);

        if (cache.removePlayer(userId))
            log.info("Removed player {} from lobby {}", userId, lobbyId);

        if (cache.getPlayers().isEmpty()) {
            lobbyCacheService.remove(lobbyId);
        } else {
            lobbyCacheService.put(lobbyId, cache);
        }

        wsNotificationService.notifyPlayerLeftLobby(player, lobbyId);
    }

    public StartGameResponse startGame(StartGameRequest request) {

        Lobby lobby = lobbyRepository.findById(request.lobbyId())
                .orElseThrow(() -> new LobbyNotFoundByIdException(request.lobbyId()));

        if (lobby.getHostUserId() != request.hostUserId())
            throw new AbuseOfAuthorityException(
                    String.format("Non-host player tried to start the game (lobbyId: %d, userId: %d)", lobby.getId(),
                            request.hostUserId()));

        LobbyCache cache = Optional.ofNullable(lobbyCacheService.get(request.lobbyId()))
                .orElseThrow(() -> new LobbyCacheNotFoundByIdException(request.lobbyId()));

        if (cache.getInitGameStartTimestamp() != null)
            throw new GameAlreadyStartedException(lobby.getId());

        cache.setInitGameStartTimestamp(Instant.now().toEpochMilli());
        lobbyCacheService.put(lobby.getId(), cache);

        gameService.startGame(lobby.getId());

        Runnable swapTask = () -> {
            gameService.swapCards(lobby.getId());
            log.info("[LOBBY] Swapping cards in lobby {}", lobby.getId());
        };

        taskManager.scheduleRepeatedLobbyTask(lobby.getId(), swapTask, lobby.getMoveTimeout());

        return new StartGameResponse(request.lobbyId(),
                String.format("Game started in the lobby %d", request.lobbyId()),
                LobbyAction.GAME_STARTED);
    }

    private String getDisplayName(UserDto user) {
        if (user.getUsername() != null && user.getUsername() != "")
            return user.getUsername();
        else
            return "Player " + user.getId();
    }
}
