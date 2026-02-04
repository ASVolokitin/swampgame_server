package com.swampgame.game.feign;

import com.swampgame.common.dto.user.UserDto;
import com.swampgame.common.dto.user.request.IncreaseUserExpRequest;
import com.swampgame.common.dto.user.request.UpdateUserBalanceRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "${user-service.name}", url = "${user-service.url:}", path = "/api/users")
public interface IUserClient {

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id);

    @PostMapping("/update_balance/")
    public ResponseEntity<?> updateBalance(@Valid @RequestBody UpdateUserBalanceRequest request);

    @PostMapping("/increase_exp/")
    public ResponseEntity<?> addExp(@Valid @RequestBody IncreaseUserExpRequest request);

}