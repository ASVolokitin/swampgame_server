package com.swampgame.user_service.repository;

import com.swampgame.user_service.enums.FriendshipStatus;
import com.swampgame.user_service.model.Friendship;
import com.swampgame.user_service.model.FriendshipId;
import com.swampgame.user_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, FriendshipId> {

    List<Friendship> findByAddressee_TelegramIdOrRequester_TelegramId(
            Long addresseeTelegramId,
            Long requesterTelegramId);

    List<Friendship> findByRequester_telegramIdAndStatus(Long telegramId, FriendshipStatus status);

    List<Friendship> findByAddressee_telegramIdAndStatus(Long telegramId, FriendshipStatus status);

    Optional<Friendship> findByRequesterAndAddressee(User requester, User addressee);

}
