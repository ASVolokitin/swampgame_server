package com.swampgame.auth_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.swampgame.auth_service.dto.AuthResponse;
import com.swampgame.auth_service.dto.GetOrCreateByTgIdRequest;
import com.swampgame.auth_service.dto.InitDataRequest;
import com.swampgame.auth_service.dto.TelegramIdResponse;
import com.swampgame.auth_service.dto.UserIdResponse;
import com.swampgame.auth_service.feign.IUserClient;
import com.swampgame.auth_service.service.AuthService;
import com.swampgame.common.dto.user.UserDto;
import com.swampgame.common.jwt.JwtService;
import com.swampgame.common.jwt.models.JwtPayload;
import com.swampgame.common.jwt.models.TelegramUserDto;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
  private final AuthService authService;
  private final JwtService jwtService;
  private final IUserClient userClient;

  @GetMapping({ "/", "" })
  public String healthCheck() {
    System.err.println("health");
    return "OK";
  }

  @PostMapping({ "/telegram", "/telegram/" })
  public ResponseEntity<?> authorize(@RequestBody InitDataRequest body) {
    // 0. read params
    var params = body.getParams();
    if (params.isEmpty()) {
      return ResponseEntity.badRequest().body("Init data is empty");
    }

    // 1. validate
    String datacheck = InitDataRequest.getDatacheck(params);
    boolean ok = this.authService.authorize(params, datacheck);
    if (!ok) {
      return ResponseEntity.status(401).body("Invalid hash");
    }

    // 2. issue a jwt
    TelegramUserDto telegramUser = body.getUser();
    if (telegramUser == null) {
      return ResponseEntity.status(400).body("Missing Telegram user info");
    }
    JwtPayload payload = new JwtPayload();

    String username = telegramUser.getUsername() == null ? telegramUser.getFirst_name() : telegramUser.getUsername();
    UserDto user = userClient.getOrCreateByTelegramId(
        new GetOrCreateByTgIdRequest(telegramUser.getId(), username));

    payload.setId(user.getId());
    payload.setTelegramUser(telegramUser);

    String jwt = this.jwtService.issue(payload);

    var response = new AuthResponse();
    response.setUserId(user.getId());
    response.setTelegramId(telegramUser.getId());
    response.setJwt(jwt);
    return ResponseEntity.ok(response);
  }

  // validate jwt
  @PostMapping({ "/validate", "/validate/" })
  public ResponseEntity<?> validateJwt(@RequestBody String jwt) {
    try {
      this.jwtService.parseAndValidate(jwt);
    } catch (Exception e) {
      return ResponseEntity.status(401).body(e.getMessage());
    }
    return ResponseEntity.ok("OK");
  }

  @GetMapping({"/tgid_from_jwt", "/tgid_from_jwt/"})
  public ResponseEntity<TelegramIdResponse> getTelegramIdFromJwt(@RequestParam String jwt) {
    Long telegramId = jwtService.getClaim(jwt, "telegramUser", TelegramUserDto.class).getId();
    return new ResponseEntity<TelegramIdResponse>(new TelegramIdResponse(telegramId), HttpStatus.OK);
  }

  @GetMapping({"/id_from_jwt", "/id_from_jwt/"})
  public ResponseEntity<UserIdResponse> getUserIdFromJwt(@RequestParam String jwt) {
    Long userId = jwtService.getClaim(jwt, "id", Long.class);
    return new ResponseEntity<UserIdResponse>(new UserIdResponse(userId), HttpStatus.OK);
  }

}
