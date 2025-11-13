package com.swampgame.user_service.service;

import com.swampgame.common.dto.request.shop.WriteCheckRequest;
import com.swampgame.common.exception.ResourceNotFoundByIdException;
import com.swampgame.user_service.dto.request.CreateUserRequest;
import com.swampgame.user_service.dto.request.PatchUserRequest;
import com.swampgame.user_service.exception.UserNotFoundByTelegramIdException;
import com.swampgame.user_service.model.User;
import com.swampgame.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


import java.util.List;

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

    public Long createUser(CreateUserRequest request) {
        User user = new User(
            request.telegramId(),
            request.username() == null ? "Stripizdrik" : request.username(),
            1,
            0,
            0L
        );

        user = userRepository.save(user);

        return user.getId();
    }

    public Long patchUser(Long id, PatchUserRequest request) {

        User user = getUserByTelegramId(id);

        if (request.username() != null) user.setUsername(request.username());
        if (request.level() != null) user.setLevel(request.level());
        if (request.xp() != null) user.setXp(request.xp());
        if (request.balance() != null) user.setBalance(request.balance());

        userRepository.save(user);

        return user.getId();
    }

    public Long writeCheck(WriteCheckRequest request) {
        User user = getUserByTelegramId(request.userTelegramId());
    }
}
