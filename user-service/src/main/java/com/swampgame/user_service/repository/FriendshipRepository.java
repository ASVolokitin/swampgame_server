package com.swampgame.user_service.repository;

import com.swampgame.user_service.enums.FriendshipStatus;
import com.swampgame.user_service.model.Friendship;
import com.swampgame.user_service.model.FriendshipId;
import com.swampgame.user_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, FriendshipId> {

    List<Friendship> findByAddressee_IdOrRequester_Id(
            Long addresseeId,
            Long requesterId);

    List<Friendship> findByRequester_IdAndStatus(Long requesterId, FriendshipStatus status);

    List<Friendship> findByAddressee_IdAndStatus(Long addresseeId, FriendshipStatus status);

    Optional<Friendship> findByRequesterAndAddressee(User requester, User addressee);

    List<Friendship> findByStatusAndRequester_IdOrStatusAndAddressee_Id(
            FriendshipStatus status1, Long requesterId,
            FriendshipStatus status2, Long addresseeId);
}
