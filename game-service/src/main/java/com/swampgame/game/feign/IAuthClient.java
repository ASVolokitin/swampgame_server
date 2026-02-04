package com.swampgame.game.feign;
import com.swampgame.game.api.dto.response.TelegramIdResponse;
import com.swampgame.game.api.dto.response.UserIdResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "${auth-service.name}", url = "${auth-service.url:}", path = "/api/auth")
public interface IAuthClient {

    @GetMapping("/tgid_from_jwt")
    public ResponseEntity<TelegramIdResponse> getTelegramIdFromJwt(@RequestParam String jwt);

  @GetMapping("/id_from_jwt")
  public ResponseEntity<UserIdResponse> getUserIdFromJwt(@RequestParam String jwt);

}
