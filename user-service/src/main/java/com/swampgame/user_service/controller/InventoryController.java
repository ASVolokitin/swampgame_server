package com.swampgame.user_service.controller;

import com.swampgame.common.dto.inventory.AddItemsRequest;
import com.swampgame.common.dto.response.Response;
import com.swampgame.user_service.dto.request.inventory.ShareItemRequest;
import com.swampgame.user_service.dto.request.inventory.TakeawayItemRequest;
import com.swampgame.user_service.dto.request.inventory.UseItemRequest;
import com.swampgame.user_service.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/add")
    public ResponseEntity<?> addItems(@Valid @RequestBody AddItemsRequest request) {
        inventoryService.addItem(request);
        return new ResponseEntity<>(new Response(String.format("Added %d of item %d to user with telegramId %d", request.itemCount(), request.itemId(), request.userTelegramId())), HttpStatus.OK);
    }

    @PostMapping("/share")
    public ResponseEntity<?> shareItem(@Valid @RequestBody ShareItemRequest request) {
        inventoryService.shareItem(request);
        return new ResponseEntity<>(new Response(String.format("User %d shared item (id = %d) with user %d", request.userTelegramId(), request.itemId(), request.friendTelegramId())), HttpStatus.OK);
    }

    @PostMapping("/takeaway")
    public ResponseEntity<?> takeawayItem(@Valid @RequestBody TakeawayItemRequest request) {
        inventoryService.takeawayItem(request);
        return new ResponseEntity<>(new Response(String.format("User %d took away item (id = %d) from user %d", request.userTelegramId(), request.itemId(), request.friendTelegramId())), HttpStatus.OK);
    }

    @PostMapping("/use")
    public ResponseEntity<?> useItem(@Valid @RequestBody UseItemRequest request) {
        inventoryService.useItem(request);
        return new ResponseEntity<>(String.format("User %d used item (id = %d)", request.userTelegramId(), request.itemId()), HttpStatus.OK);
    }
    
}
