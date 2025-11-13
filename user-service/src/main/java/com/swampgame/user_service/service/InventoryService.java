package com.swampgame.user_service.service;

import com.swampgame.user_service.model.Item;
import com.swampgame.common.dto.request.inventory.AddItemsRequest;
import com.swampgame.user_service.exception.UserNotFoundByTelegramIdException;
import com.swampgame.user_service.feign.IShopClient;
import com.swampgame.user_service.model.InventoryItem;
import com.swampgame.user_service.model.InventoryItemId;
import com.swampgame.user_service.model.User;
import com.swampgame.user_service.repository.InventoryRepository;
import com.swampgame.user_service.repository.SharedInventoryRepository;
import com.swampgame.user_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final IShopClient shopClient;

    private final InventoryRepository inventoryRepository;
    private final SharedInventoryRepository sharedInventoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public void addItem(AddItemsRequest request) {
        User user = userRepository.findByTelegramId(request.userTelegramId())
                .orElseThrow(() -> new UserNotFoundByTelegramIdException(request.userTelegramId()));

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

}
