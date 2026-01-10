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

    public List<Friendship> getAllFriendshipsByUserTelegramId(Long telegramId) {
        return friendshipRepository
                .findByAddressee_TelegramIdOrRequester_TelegramId(telegramId, telegramId);
    }

    public List<Friendship> getAllFriendsByUserTelegramId(Long telegramId) {
        return friendshipRepository.findByAddressee_telegramIdAndStatus(telegramId, FriendshipStatus.ACCEPTED);
    }

    public List<Friendship> getIncomingFriendReqestsByUserTelegramId(Long telegramId) {
        return friendshipRepository.findByAddressee_telegramIdAndStatus(telegramId, FriendshipStatus.PENDING);
    }

    public List<Friendship> getOutgoingFriendReqestsByUserTelegramId(Long telegramId) {
        return friendshipRepository.findByRequester_telegramIdAndStatus(telegramId, FriendshipStatus.PENDING);
    }

    public FriendshipId offerFriendship(FriendshipRequest request) {

        User requester = userService.getUserByTelegramId(request.requesterTelegramId());
        User addressee = userService.getUserByTelegramId(request.addresseeTelegramId());

        boolean exists = friendshipRepository.findByRequesterAndAddressee(requester, addressee).isPresent();

        if (exists) {
            throw new FriendshipAlreadyExistsException(requester.getId(), addressee.getId());
        }

        Friendship friendship = new Friendship(requester, addressee);
        friendship = friendshipRepository.save(friendship);
        return friendship.getId();
    }

    public FriendshipId acceptFriendship(FriendshipRequest request) {

        User requester = userService.getUserByTelegramId(request.requesterTelegramId());
        User addressee = userService.getUserByTelegramId(request.addresseeTelegramId());

        Friendship friendship = friendshipRepository
                .findByRequesterAndAddressee(requester, addressee)
                .orElseThrow(() -> new FriendshipDoesNotExistException(requester.getId(), addressee.getId()));

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        return friendshipRepository.save(friendship).getId();
    }

    public void deleteFriendship(FriendshipRequest request) {

        User requester = userService.getUserByTelegramId(request.requesterTelegramId());
        User addressee = userService.getUserByTelegramId(request.addresseeTelegramId());

        Friendship friendship = friendshipRepository
                .findByRequesterAndAddressee(requester, addressee)
                .orElseThrow(() -> new FriendshipDoesNotExistException(requester.getId(), addressee.getId()));

        friendshipRepository.delete(friendship);
    }

}
