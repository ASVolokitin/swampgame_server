package com.swampgame.user_service.repository;


import com.swampgame.user_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    public Optional<User> findByTelegramId(Long telegramId);

    public Optional<User> findById(Long id);

}