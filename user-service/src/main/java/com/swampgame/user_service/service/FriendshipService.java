package com.swampgame.user_service.service;

import com.swampgame.user_service.dto.request.FriendshipRequest;
import com.swampgame.user_service.enums.FriendshipStatus;
import com.swampgame.user_service.exception.FriendshipAlreadyExistsException;
import com.swampgame.user_service.exception.FriendshipDoesNotExistException;
import com.swampgame.user_service.model.Friendship;
import com.swampgame.user_service.model.FriendshipId;
import com.swampgame.user_service.model.User;
import com.swampgame.user_service.repository.FriendshipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserService userService;

    public List<Friendship> getAllFriendshipsByUserId(Long userId) {
        return friendshipRepository.findByAddressee_IdOrRequester_Id(userId, userId);
    }

    public List<Friendship> getAllFriendsByUserId(Long userId) {
        return friendshipRepository
                .findByStatusAndRequester_IdOrStatusAndAddressee_Id(
                        FriendshipStatus.ACCEPTED, userId,
                        FriendshipStatus.ACCEPTED, userId);
    }

    public List<Friendship> getIncomingFriendRequestsByUserId(Long userId) {
        return friendshipRepository.findByAddressee_IdAndStatus(userId, FriendshipStatus.PENDING);
    }

    public List<Friendship> getOutgoingFriendRequestsByUserId(Long userId) {
        return friendshipRepository.findByRequester_IdAndStatus(userId, FriendshipStatus.PENDING);
    }

    public boolean areFriends(Long user1Id, Long user2Id) {
        if (user1Id.equals(user2Id)) {
            return false; // or true, depending on your business rules
        }

        return friendshipRepository.existsFriendshipBetween(
                user1Id,
                user2Id,
                FriendshipStatus.ACCEPTED);
    }

    public FriendshipId offerFriendship(FriendshipRequest request) {

        Long requesterId = request.requesterUserId();
        Long addresseeId = request.addresseeUserId();

        if (requesterId.equals(addresseeId)) {
            throw new IllegalArgumentException("Cannot friend yourself");
        }

        if (friendshipRepository.existsAnyFriendshipBetween(requesterId, addresseeId)) {
            throw new FriendshipAlreadyExistsException(requesterId, addresseeId);
        }

        User requester = userService.getUserById(requesterId);
        User addressee = userService.getUserById(addresseeId);

        Friendship friendship = new Friendship(requester, addressee);
        return friendshipRepository.save(friendship).getId();
    }

    public FriendshipId acceptFriendship(FriendshipRequest request) {

        User requester = userService.getUserById(request.requesterUserId());
        User addressee = userService.getUserById(request.addresseeUserId());

        Friendship friendship = friendshipRepository
                .findByRequesterAndAddressee(requester, addressee)
                .orElseThrow(() -> new FriendshipDoesNotExistException(
                        requester.getId(), addressee.getId()));

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        return friendshipRepository.save(friendship).getId();
    }

    public void deleteFriendship(FriendshipRequest request) {

        User requester = userService.getUserById(request.requesterUserId());
        User addressee = userService.getUserById(request.addresseeUserId());

        Friendship friendship = friendshipRepository
                .findByRequesterAndAddressee(requester, addressee)
                .orElseThrow(() -> new FriendshipDoesNotExistException(
                        requester.getId(), addressee.getId()));

        friendshipRepository.delete(friendship);
    }
}
