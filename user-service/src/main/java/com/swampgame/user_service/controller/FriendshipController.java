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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/friendships")
@RequiredArgsConstructor
public class FriendshipController {

    private final FriendshipService friendshipService;

    @GetMapping("/{telegramId}")
    public ResponseEntity<?> getAllFriendshipsByUserTelegramId(@PathVariable Long telegramId) {
        return new ResponseEntity<>(friendshipService.getAllFriendshipsByUserTelegramId(telegramId)
            .stream()
            .map(Friendship::toDto)
            .toList(),
             HttpStatus.OK);
    }

    @GetMapping("/friends/{telegramId}")
    public ResponseEntity<?> getAllFriendsByUserTelegramId(@PathVariable Long telegramId) {
        return new ResponseEntity<>(friendshipService.getAllFriendsByUserTelegramId(telegramId)
            .stream()
            .map(Friendship::toDto)
            .toList(),
             HttpStatus.OK);
    }

    @GetMapping("/requests/incoming/{telegramId}")
    public ResponseEntity<?> getIncomingFriendRequestsByUserTelegramId(@PathVariable Long telegramId) {
        return new ResponseEntity<>(friendshipService.getIncomingFriendReqestsByUserTelegramId(telegramId)
            .stream()
            .map(Friendship::toDto)
            .toList(),
             HttpStatus.OK);
    }

    @GetMapping("/requests/outcoming/{telegramId}")
    public ResponseEntity<?> getOutgoingFriendReqestsByUserTelegramId(@PathVariable Long telegramId) {
        return new ResponseEntity<>(friendshipService.getOutgoingFriendReqestsByUserTelegramId(telegramId)
            .stream()
            .map(Friendship::toDto)
            .toList(),
             HttpStatus.OK);
    }
    
    @PostMapping("/")
    public ResponseEntity<?> offerFriendship(@Valid @RequestBody FriendshipRequest request) {
        friendshipService.offerFriendship(request);
        Response response = new Response(String.format("Offered friendship from %d to %d", request.requesterTelegramId(), request.addresseeTelegramId()));
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PatchMapping("/accept")
    public ResponseEntity<?> acceptFriendship(@Valid @RequestBody FriendshipRequest request) {
        friendshipService.acceptFriendship(request);
        Response response = new Response(String.format("User %d accepted friend request from user %d", request.addresseeTelegramId(), request.requesterTelegramId()));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/")
    public ResponseEntity<?> deleteFriendship(@Valid @RequestBody FriendshipRequest request) {
        friendshipService.deleteFriendship(request);
        Response response = new Response(String.format("Deleted friendship between %d and %d", request.requesterTelegramId(), request.addresseeTelegramId()));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
