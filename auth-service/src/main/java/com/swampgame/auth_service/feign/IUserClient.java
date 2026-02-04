package com.swampgame.auth_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.swampgame.auth_service.dto.CreateUserRequest;
import com.swampgame.auth_service.dto.GetOrCreateByTgIdRequest;
import com.swampgame.common.dto.user.UserDto;

import jakarta.validation.Valid;

@FeignClient(name = "${user-service.name}", url = "${user-service.url:}", path = "/api/users")
public interface IUserClient {
    @GetMapping("by-tg/{telegramId}")
    public ResponseEntity<UserDto> getUserByTelegramId(@PathVariable Long telegramId);

    @PostMapping("/by-tg/")
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest request);

    @PostMapping("/by-tg/create-or-fetch/")
    public UserDto getOrCreateByTelegramId(@Valid @RequestBody GetOrCreateByTgIdRequest request);
}
