package com.swampgame.user_service.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.swampgame.common.dto.user.request.DecreaseOrZeroizeUserBalanceRequest;
import com.swampgame.common.dto.user.request.IncreaseUserBalanceRequest;
import com.swampgame.common.dto.user.request.IncreaseUserExpRequest;
import com.swampgame.common.dto.user.request.UpdateUserBalanceRequest;
import com.swampgame.user_service.dto.request.CreateUserRequest;
import com.swampgame.user_service.dto.request.PatchUserRequest;
import com.swampgame.user_service.exception.UserNotFoundByTelegramIdException;
import com.swampgame.user_service.model.User;
import com.swampgame.user_service.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundByTelegramIdException(id));
    }

    public User getUserByTelegramId(Long id) {
        return userRepository.findByTelegramId(id)
                .orElseThrow(() -> new UserNotFoundByTelegramIdException(id));
    }

    public void deleteUserById(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    public void deleteUserByTelegramId(Long id) {
        User user = getUserByTelegramId(id);
        userRepository.delete(user);
    }

    public Long createUser(CreateUserRequest request) {
        User user = new User(
                request.telegramId(),
                request.username() == null ? "Stripizdrik" : request.username(),
                1,
                0,
                0L,
                request.photoUrl());

        user = userRepository.save(user);

        return user.getId();
    }

    public Long patchUser(PatchUserRequest request) {

        User user = getUserByTelegramId(request.telegramId());

        if (request.username() != null)
            user.setUsername(request.username());
        if (request.level() != null)
            user.setLevel(request.level());
        if (request.xp() != null)
            user.setXp(request.xp());
        if (request.balance() != null)
            user.setBalance(request.balance());

        userRepository.save(user);

        return user.getId();
    }

    public Long increaseBalance(IncreaseUserBalanceRequest request) {

        User user = getUserById(request.userId());
        user.setBalance(user.getBalance() + request.delta());
        userRepository.save(user);

        return user.getId();
    }

    public Long decreaseOrZeroizeBalance(DecreaseOrZeroizeUserBalanceRequest request) {
        User user = getUserById(request.userId());
        user.setBalance(Math.max(0, user.getBalance() - request.amountOfMoneyToTake()));
        userRepository.save(user);

        return user.getId();
    }

    public Long updateBalance(UpdateUserBalanceRequest request) {
        User user = getUserById(request.userId());
        user.setBalance(Math.max(0, user.getBalance() + request.delta()));
        userRepository.save(user);

        return user.getId();
    }

    public Long increaseExp(IncreaseUserExpRequest request) {
        User user = getUserById(request.userId());
        Integer expLeftToAdd = request.addedExp();

        if (expLeftToAdd >= (user.getLevel() * 100) - user.getXp()) {
            while (expLeftToAdd >= (user.getLevel() * 100) - user.getXp()) {
                expLeftToAdd -= (user.getLevel() * 100) - user.getXp();
                user.setLevel(user.getLevel() + 1);
                user.setXp(0);
            }
        }
        user.setXp(user.getXp() + expLeftToAdd);
        userRepository.save(user);

        return user.getId();
    }

    @Transactional
    public User getOrCreateByTelegramId(Long telegramId, String username) {
        return userRepository.findByTelegramId(telegramId)
                .orElseGet(() -> createAndFetchUser(telegramId, username));
    }

    private User createAndFetchUser(Long telegramId, String username) {
        try {
            User user = new User(
                    telegramId,
                    username == null ? "Stripizdrik" : username,
                    1,
                    0,
                    0L,
                    null);
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            return userRepository.findByTelegramId(telegramId)
                    .orElseThrow(() -> new IllegalStateException(
                            "User with telegramId " + telegramId + " was created concurrently but not found"));
        }
    }

    public void setPhotoUrl(Long userId, String photoUrl) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalStateException(
                "User with id " + userId + " not found"));
        user.setPhotoUrl(photoUrl);
        userRepository.save(user);
    }
}
