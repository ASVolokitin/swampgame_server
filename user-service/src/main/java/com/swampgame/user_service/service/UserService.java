package com.swampgame.user_service.service;

import com.swampgame.user_service.dto.request.UserRequest;
import com.swampgame.user_service.exception.UserNotFoundException;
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
        .orElseThrow(() -> new UserNotFoundException(id));
    }

    public void deleteUserById(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    public Long createUser(UserRequest request) {
        User user = new User(
            request.telegramId(),
            request.username(),
            0,
            0
        );

        user = userRepository.save(user);

        return user.getId();
    }

    public void updateUserUsername(Long id, UserRequest request) {
        User user = getUserById(id);
        user.setUsername(request.username());
        
        userRepository.save(user);
    }


}
