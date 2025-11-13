package com.swampgame.user_service.service;

import com.swampgame.user_service.exception.UserDoesNotHaveItemException;
import com.swampgame.user_service.exception.UserDoesNotShareItemException;
import com.swampgame.user_service.model.*;
import com.swampgame.common.dto.inventory.AddItemsRequest;
import com.swampgame.user_service.dto.request.inventory.ShareItemRequest;
import com.swampgame.user_service.dto.request.inventory.TakeawayItemRequest;
import com.swampgame.user_service.dto.request.inventory.UseItemRequest;
import com.swampgame.user_service.feign.IShopClient;
import com.swampgame.user_service.repository.InventoryRepository;
import com.swampgame.user_service.repository.SharedInventoryRepository;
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

        if (inventoryItem.getItemCount() == 0)
            throw new UserDoesNotHaveItemException(request.userTelegramId(), request.itemId());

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
        if (inventoryItem.getItemCount() == 0)
            inventoryRepository.delete(inventoryItem);
        else
            inventoryRepository.save(inventoryItem);
        sharedItem.setItemCount(sharedItem.getItemCount() + 1);
        sharedInventoryRepository.save(sharedItem);
    }

    public boolean pickFromFriend(User owner, User friend, Item item) {
        SharedInventoryItem sharedItem = sharedInventoryRepository
                .findByOwnerIdAndFriendIdAndItemId(owner.getId(), friend.getId(), item.getId())
                .orElseThrow(() -> new UserDoesNotShareItemException(owner.getTelegramId(),
                        friend.getTelegramId(), item.getId()));

        if (sharedItem.getItemCount() == 0)
            throw new UserDoesNotShareItemException(owner.getTelegramId(), friend.getTelegramId(), item.getId());

        sharedItem.setItemCount(sharedItem.getItemCount() - 1);
        if (sharedItem.getItemCount() == 0)
            sharedInventoryRepository.delete(sharedItem);
        else
            sharedInventoryRepository.save(sharedItem);

        return true;
    }

    @Transactional
    public boolean takeawayItem(TakeawayItemRequest request) {

        User user = userService.getUserByTelegramId(request.userTelegramId());
        User friend = userService.getUserByTelegramId(request.friendTelegramId());
        Item item = (Item) shopClient.getItemById(request.itemId()).getBody();

        if (pickFromFriend(user, friend, item)) {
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

            inventoryItem.setItemCount(inventoryItem.getItemCount() + 1);
            inventoryRepository.save(inventoryItem);
        }

        return true;
    }

    @Transactional
    public boolean useItem(UseItemRequest request) {

        User user = userService.getUserByTelegramId(request.userTelegramId());
        Item item = (Item) shopClient.getItemById(request.itemId()).getBody();

        InventoryItem inventoryItem = inventoryRepository
                .findByUserIdAndItemId(user.getId(), request.itemId())
                .orElse(null);

        if (inventoryItem == null || inventoryItem.getItemCount() <= 0) {

            List<SharedInventoryItem> shared = sharedInventoryRepository.findAllByOwnerIdAndItemId(user.getId(),
                    request.itemId());

            for (SharedInventoryItem row : shared) {

                if (pickFromFriend(row.getOwner(), row.getFriend(), row.getItem()))
                    return true;

            }

            throw new UserDoesNotHaveItemException(request.userTelegramId(), request.itemId());

        } else {
            inventoryItem.setItemCount(inventoryItem.getItemCount() - 1);
            if (inventoryItem.getItemCount() == 0)
                inventoryRepository.delete(inventoryItem);
            else
                inventoryRepository.save(inventoryItem);
            return true;
        }

    }

}
