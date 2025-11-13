package com.swampgame.user_service.repository;

import com.swampgame.user_service.enums.FriendshipStatus;
import com.swampgame.user_service.model.Friendship;
import com.swampgame.user_service.model.FriendshipId;
import com.swampgame.user_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, FriendshipId> {

    @Query("SELECT f FROM Friendship f " +
           "WHERE (f.addressee.telegramId = :telegramId OR f.requester.telegramId = :telegramId) " +
           "AND f.status = :status")
    List<Friendship> findByUserTelegramIdAndStatus(@Param("telegramId") Long telegramId);

    List<Friendship> findByRequester_telegramIdAndStatus(Long telegramId, FriendshipStatus status);

    List<Friendship> findByAddressee_telegramIdAndStatus(Long telegramId, FriendshipStatus status);

    Optional<Friendship> findByRequesterAndAddressee(User requester, User addressee);

}
