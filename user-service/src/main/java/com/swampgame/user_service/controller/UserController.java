package com.swampgame.user_service.controller;

import static com.swampgame.common.utils.ResponseBuilder.successfulCreationById;
import static com.swampgame.common.utils.ResponseBuilder.successfulDeletionById;
import static com.swampgame.common.utils.ResponseBuilder.successfulUpdateById;

import com.swampgame.user_service.dto.request.CreateUserRequest;
import com.swampgame.user_service.dto.request.PatchUserRequest;
import com.swampgame.user_service.model.User;
import com.swampgame.user_service.service.UserService;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;

    @GetMapping("/")
    public ResponseEntity<?> getAllUsers() {
        return new ResponseEntity<>(userService.getAllUsers(), HttpStatus.NOT_FOUND);
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUserById(@PathVariable Long id) {
        userService.deleteUserById(id);
        return new ResponseEntity<>(successfulDeletionById("user", id), HttpStatus.OK);
    }

    @PostMapping("/")
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest request) {
        Long id = userService.createUser(request);
        return new ResponseEntity<>(successfulCreationById("user", id), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patchUser(@PathVariable Long userTelegramId, @Valid @RequestBody PatchUserRequest request) {
        userService.patchUser(userTelegramId, request);
        return new ResponseEntity<>(successfulUpdateById("user", userTelegramId), HttpStatus.OK);
    }



}
