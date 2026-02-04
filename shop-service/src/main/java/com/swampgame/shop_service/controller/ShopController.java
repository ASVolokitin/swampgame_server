package com.swampgame.shop_service.controller;

import com.swampgame.shop_service.dto.request.BuyItemsRequest;
import com.swampgame.shop_service.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shop")
public class ShopController {

    private final ShopService shopService;

    @PostMapping("/buy")
    public ResponseEntity<?> buyItems(@RequestBody BuyItemsRequest request) {
        shopService.buyItems(request);
        return new ResponseEntity<>(String.format("User %d bought %d of item %d", request.userTelegramId(), request.itemCount(), request.itemCount()), HttpStatus.OK);
    }
}
