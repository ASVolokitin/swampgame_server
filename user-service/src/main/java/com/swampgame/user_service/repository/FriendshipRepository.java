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

        List<Friendship> findByAddressee_IdOrRequester_Id(
                        Long addresseeId,
                        Long requesterId);

        List<Friendship> findByRequester_IdAndStatus(Long requesterId, FriendshipStatus status);

        List<Friendship> findByAddressee_IdAndStatus(Long addresseeId, FriendshipStatus status);

        Optional<Friendship> findByRequesterAndAddressee(User requester, User addressee);

        List<Friendship> findByStatusAndRequester_IdOrStatusAndAddressee_Id(
                        FriendshipStatus status1, Long requesterId,
                        FriendshipStatus status2, Long addresseeId);

        @Query("""
                        select count(f) > 0 from Friendship f
                        where f.status = :status
                        and (
                                (f.requester.id = :user1 and f.addressee.id = :user2)
                                or (f.requester.id = :user2 and f.addressee.id = :user1)
                        )
                        """)
        boolean existsFriendshipBetween(
                        @Param("user1") Long user1Id,
                        @Param("user2") Long user2Id,
                        @Param("status") FriendshipStatus status);

        @Query("""
                        select count(f) > 0 from Friendship f
                        where (
                                (f.requester.id = :user1 and f.addressee.id = :user2)
                                or (f.requester.id = :user2 and f.addressee.id = :user1)
                        )
                        """)
        boolean existsAnyFriendshipBetween(
                        @Param("user1") Long user1Id,
                        @Param("user2") Long user2Id);
}
