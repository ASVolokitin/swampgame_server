package com.swampgame.shop_service.service;

import com.swampgame.common.dto.request.inventory.AddItemsRequest;
import com.swampgame.shop_service.dto.model.Item;
import com.swampgame.shop_service.dto.request.BuyItemsRequest;
import com.swampgame.shop_service.exception.ItemNotFoundByIdException;
import com.swampgame.shop_service.feign.IUserInventoryClient;
import com.swampgame.shop_service.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ShopService {

    private final IUserInventoryClient  userInventoryClient;

    private final ItemRepository itemRepository;

    public void buyItem(BuyItemsRequest request) {
        Item item = itemRepository.findById(request.itemId())
                .orElseThrow(() -> new ItemNotFoundByIdException(request.itemId()));

        AddItemsRequest addRequest = new AddItemsRequest(request.userTelegramId(), request.itemId(), request.itemCount());
        userInventoryClient.addItems(addRequest);

    }
}
