package com.swampgame.shop_service.feign;

import com.swampgame.common.dto.inventory.AddItemsRequest;
import com.swampgame.common.dto.user.UserDto;
import com.swampgame.common.dto.user.request.DecreaseOrZeroizeUserBalanceRequest;
import com.swampgame.common.dto.user.request.IncreaseUserBalanceRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "shop-service", url = "${user-service.url:}", path = "/api/users")
public interface IUserClient {

    @PostMapping("inventory/add")
    public ResponseEntity<?> addItems(@Valid @RequestBody AddItemsRequest request);

    @GetMapping("by-tg/{telegramId}")
    public ResponseEntity<UserDto> getUserByTelegramId(@PathVariable("telegramId") Long telegramId);

    @PostMapping("increase_balance/")
    public ResponseEntity<?> increaseBalance(@Valid @RequestBody IncreaseUserBalanceRequest request);

    @PostMapping("/decrease_balance/")
    public ResponseEntity<?> decreaseBalance(@Valid @RequestBody DecreaseOrZeroizeUserBalanceRequest request);
}
