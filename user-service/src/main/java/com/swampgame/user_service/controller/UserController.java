package com.swampgame.user_service.controller;

import static com.swampgame.common.utils.ResponseBuilder.successfulCreationById;
import static com.swampgame.common.utils.ResponseBuilder.successfulDeletionById;
import static com.swampgame.common.utils.ResponseBuilder.successfulUpdateById;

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

import com.swampgame.common.dto.response.Response;
import com.swampgame.common.dto.user.UserDto;
import com.swampgame.common.dto.user.request.DecreaseOrZeroizeUserBalanceRequest;
import com.swampgame.common.dto.user.request.IncreaseUserBalanceRequest;
import com.swampgame.common.dto.user.request.IncreaseUserExpRequest;
import com.swampgame.common.dto.user.request.UpdateUserBalanceRequest;
import com.swampgame.user_service.dto.request.CreateUserRequest;
import com.swampgame.user_service.dto.request.GetOrCreateByTgIdRequest;
import com.swampgame.user_service.dto.request.PatchUserRequest;
import com.swampgame.user_service.dto.request.SetPhotoRequest;
import com.swampgame.user_service.model.User;
import com.swampgame.user_service.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/")
    public ResponseEntity<?> getAllUsers() {
        return new ResponseEntity<>(userService.getAllUsers().stream().map(User::toUserDto).toList(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return new ResponseEntity<>(userService.getUserById(id).toUserDto(), HttpStatus.OK);
    }

    @GetMapping("/by-tg/{telegramId}")
    public ResponseEntity<?> getUserByTelegramId(@PathVariable Long telegramId) {
        return new ResponseEntity<>(userService.getUserByTelegramId(telegramId).toUserDto(), HttpStatus.OK);
    }

    @PostMapping("/by-tg/create-or-fetch/")
    public UserDto getOrCreateByTelegramId(@Valid @RequestBody GetOrCreateByTgIdRequest request) {
        User user = userService.getOrCreateByTelegramId(request.telegramId(), request.username());
        return user.toUserDto();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUserById(@PathVariable Long id) {
        userService.deleteUserById(id);
        return new ResponseEntity<>(successfulDeletionById("user", id), HttpStatus.OK);
    }

    @DeleteMapping("/by-tg/{telegramId}")
    public ResponseEntity<?> deleteUserByTelegramId(@PathVariable Long telegramId) {
        userService.deleteUserByTelegramId(telegramId);
        return new ResponseEntity<>(successfulDeletionById("user", telegramId), HttpStatus.OK);
    }

    @PostMapping("/by-tg/")
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest request) {
        Long id = userService.createUser(request);
        return new ResponseEntity<>(successfulCreationById("user", id), HttpStatus.CREATED);
    }

    @PatchMapping("/by-tg/")
    public ResponseEntity<?> patchUser(@Valid @RequestBody PatchUserRequest request) {
        userService.patchUser(request);
        return new ResponseEntity<>(successfulUpdateById("user", request.telegramId()), HttpStatus.OK);
    }

    @PostMapping("/increase_balance/")
    public ResponseEntity<?> increaseBalance(@Valid @RequestBody IncreaseUserBalanceRequest request) {
        userService.increaseBalance(request);
        return new ResponseEntity<>(
                new Response(
                        String.format("Balance of user (id = %d) was increased by %d", request.userId(),
                                request.delta())),
                HttpStatus.OK);
    }

    @PostMapping("/update_balance/")
    public ResponseEntity<?> updateBalance(@Valid @RequestBody UpdateUserBalanceRequest request) {
        userService.updateBalance(request);
        return new ResponseEntity<>(
                new Response(
                        String.format("Balance of user (id = %d) was changed by %d", request.userId(),
                                request.delta())),
                HttpStatus.OK);
    }

    @PostMapping("/decrease_balance/")
    public ResponseEntity<?> decreaseBalance(@Valid @RequestBody DecreaseOrZeroizeUserBalanceRequest request) {
        userService.decreaseOrZeroizeBalance(request);
        return new ResponseEntity<>(new Response(String.format("Balance of user (id = %d) was increased by %d",
                request.userId(), request.amountOfMoneyToTake())), HttpStatus.OK);
    }

    @PostMapping("/increase_exp/")
    public ResponseEntity<?> addExp(@Valid @RequestBody IncreaseUserExpRequest request) {
        userService.increaseExp(request);
        return new ResponseEntity<>(new Response(String.format("Experience of user (id = %d) was increased by %d",
                request.userId(), request.addedExp())), HttpStatus.OK);
    }

    @PostMapping("/{id}/photo")
    public ResponseEntity<?> postMethodName(@PathVariable Long id, @RequestBody SetPhotoRequest request) {
        userService.setPhotoUrl(id, request.photoUrl());
        return new ResponseEntity<>(new Response(String.format("Photo for user %d updated",
                id)), HttpStatus.OK);
    }

}
