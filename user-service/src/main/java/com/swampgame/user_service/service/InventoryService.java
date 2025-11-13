package com.swampgame.user_service.service;

import com.swampgame.user_service.exception.UserDoesNotHaveItemException;
import com.swampgame.user_service.exception.UserDoesNotShareItemException;
import com.swampgame.user_service.model.*;
import com.swampgame.common.dto.inventory.AddItemsRequest;
import com.swampgame.user_service.dto.request.inventory.ShareItemRequest;
import com.swampgame.user_service.dto.request.inventory.TakeawayItemRequest;
import com.swampgame.user_service.exception.UserNotFoundByIdException;
import com.swampgame.user_service.exception.UserNotFoundByTelegramIdException;
import com.swampgame.user_service.feign.IShopClient;
import com.swampgame.user_service.repository.InventoryRepository;
import com.swampgame.user_service.repository.SharedInventoryRepository;
import com.swampgame.user_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final IShopClient shopClient;

    private final InventoryRepository inventoryRepository;
    private final SharedInventoryRepository sharedInventoryRepository;

    private final UserService userService;

    public List<InventoryItem> getInventoryItems(Long userId) {
        return inventoryRepository.findAllByUserId(userId);
    }

    @Transactional
    public void addItem(AddItemsRequest request) {
        User user = userService.getUserByTelegramId(request.userTelegramId());
        Item item = (Item) shopClient.getItemById(request.itemId()).getBody();

        InventoryItem inventoryItem = inventoryRepository
                .findByUserIdAndItemId(user.getId(), request.itemId())
                .orElseGet(() -> {
                    InventoryItem newItem = new InventoryItem();
                    newItem.setId(new InventoryItemId(user.getId(), request.itemId()));
                    newItem.setUser(user);
                    newItem.setItem(item);
                    newItem.setItemCount(0);
                    return newItem;
                });

        inventoryItem.setItemCount(inventoryItem.getItemCount() + request.itemCount());

        inventoryRepository.save(inventoryItem);
    }

    @Transactional
    public void shareItem(ShareItemRequest request) {

        User user = userService.getUserByTelegramId(request.userTelegramId());
        User friend = userService.getUserByTelegramId(request.friendTelegramId());
        Item item = (Item) shopClient.getItemById(request.itemId()).getBody();

        InventoryItem inventoryItem = inventoryRepository
                                        .findByUserIdAndItemId(user.getId(), request.itemId())
                                        .orElseThrow(() -> new UserDoesNotHaveItemException(request.userTelegramId(), request.itemId()));

        if (inventoryItem.getItemCount() == 0) throw new UserDoesNotHaveItemException(request.userTelegramId(), request.itemId());

        SharedInventoryItem sharedItem = sharedInventoryRepository
                .findByOwnerIdAndFriendIdAndItemId(user.getId(), friend.getId(), request.itemId())
                .orElseGet(() -> {
                    SharedInventoryItem newItem = new SharedInventoryItem();
                    newItem.setId(new SharedInventoryItemId(user.getId(), friend.getId(), request.itemId()));
                    newItem.setOwner(user);
                    newItem.setFriend(friend);
                    newItem.setItem(item);
                    newItem.setItemCount(0);
                    return newItem;
                });

        inventoryItem.setItemCount(inventoryItem.getItemCount() - 1);
        if (inventoryItem.getItemCount() == 0) inventoryRepository.delete(inventoryItem);
        else inventoryRepository.save(inventoryItem);
        sharedItem.setItemCount(sharedItem.getItemCount() + 1);
        sharedInventoryRepository.save(sharedItem);
    }

    @Transactional
    public void takeawayItem(TakeawayItemRequest request) {

        User user = userService.getUserByTelegramId(request.userTelegramId());
        User friend = userService.getUserByTelegramId(request.friendTelegramId());
        Item item = (Item) shopClient.getItemById(request.itemId()).getBody();

        SharedInventoryItem sharedItem = sharedInventoryRepository
                                        .findByOwnerIdAndFriendIdAndItemId(user.getId(), friend.getId(), request.itemId())
                                        .orElseThrow(() -> new UserDoesNotShareItemException(request.userTelegramId(), request.friendTelegramId(), request.itemId()));

        if (sharedItem.getItemCount() == 0) throw new UserDoesNotHaveItemException(request.userTelegramId(), request.itemId());

        InventoryItem inventoryItem = inventoryRepository
                .findByUserIdAndItemId(user.getId(), request.itemId())
                .orElseGet(() -> {
                    InventoryItem newItem = new InventoryItem();
                    newItem.setId(new InventoryItemId(user.getId(), request.itemId()));
                    newItem.setUser(user);
                    newItem.setItem(item);
                    newItem.setItemCount(0);
                    return newItem;
                });

        sharedItem.setItemCount(sharedItem.getItemCount() - 1);
        if (sharedItem.getItemCount() == 0) sharedInventoryRepository.delete(sharedItem);
        else sharedInventoryRepository.save(sharedItem);

        inventoryItem.setItemCount(inventoryItem.getItemCount() + 1);
        inventoryRepository.save(inventoryItem);
    }

}
