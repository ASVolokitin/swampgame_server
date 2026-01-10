package com.swampgame.user_service.controller;

import com.swampgame.common.dto.response.Response;
import com.swampgame.user_service.dto.request.FriendshipRequest;
import com.swampgame.user_service.model.Friendship;
import com.swampgame.user_service.service.FriendshipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/friendships")
@RequiredArgsConstructor
public class FriendshipController {

    private final FriendshipService friendshipService;

    @GetMapping("/{userId}")
    public ResponseEntity<?> getAllFriendships(@PathVariable Long userId) {
        return ResponseEntity.ok(
                friendshipService.getAllFriendshipsByUserId(userId)
                        .stream()
                        .map(Friendship::toDto)
                        .toList());
    }

    @GetMapping("/friends/{userId}")
    public ResponseEntity<?> getAllFriends(@PathVariable Long userId) {
        return ResponseEntity.ok(
                friendshipService.getAllFriendsByUserId(userId)
                        .stream()
                        .map(Friendship::toDto)
                        .toList());
    }

    @GetMapping("/requests/incoming/{userId}")
    public ResponseEntity<?> getIncomingRequests(@PathVariable Long userId) {
        return ResponseEntity.ok(
                friendshipService.getIncomingFriendRequestsByUserId(userId)
                        .stream()
                        .map(Friendship::toDto)
                        .toList());
    }

    @GetMapping("/requests/outgoing/{userId}")
    public ResponseEntity<?> getOutgoingRequests(@PathVariable Long userId) {
        return ResponseEntity.ok(
                friendshipService.getOutgoingFriendRequestsByUserId(userId)
                        .stream()
                        .map(Friendship::toDto)
                        .toList());
    }

    @PostMapping
    public ResponseEntity<?> offerFriendship(@Valid @RequestBody FriendshipRequest request) {
        friendshipService.offerFriendship(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Response(
                        "Offered friendship from %d to %d"
                                .formatted(request.requesterUserId(), request.addresseeUserId())));
    }

    @PatchMapping("/accept")
    public ResponseEntity<?> acceptFriendship(@Valid @RequestBody FriendshipRequest request) {
        friendshipService.acceptFriendship(request);
        return ResponseEntity.ok(
                new Response(
                        "User %d accepted friend request from user %d"
                                .formatted(request.addresseeUserId(), request.requesterUserId())));
    }

    @DeleteMapping
    public ResponseEntity<?> deleteFriendship(@Valid @RequestBody FriendshipRequest request) {
        friendshipService.deleteFriendship(request);
        return ResponseEntity.ok(
                new Response(
                        "Deleted friendship between %d and %d"
                                .formatted(request.requesterUserId(), request.addresseeUserId())));
    }

    @GetMapping("/are-friends")
    public ResponseEntity<?> areFriends(
            @RequestParam Long user1,
            @RequestParam Long user2) {
        boolean result = friendshipService.areFriends(user1, user2);
        return ResponseEntity.ok(result);
    }
}
