package com.swampgame.shop_service.service;

import com.swampgame.common.dto.inventory.AddItemsRequest;
import com.swampgame.common.dto.user.UserDto;
import com.swampgame.common.dto.user.request.IncreaseUserBalanceRequest;
import com.swampgame.common.dto.user.request.PatchUserRequest;
import com.swampgame.common.exception.ResourceNotFoundException;
import com.swampgame.shop_service.dto.model.Item;
import com.swampgame.shop_service.dto.request.BuyItemsRequest;
import com.swampgame.shop_service.exception.DeathInPovertyException;
import com.swampgame.shop_service.exception.ItemNotFoundByIdException;
import com.swampgame.shop_service.exception.UserNotFoundByTelegramIdException;
import com.swampgame.shop_service.feign.IUserClient;
import com.swampgame.shop_service.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ShopService {

    private final IUserClient userClient;

    private final ItemRepository itemRepository;

    public void buyItems(BuyItemsRequest request) {
        Item item = itemRepository.findById(request.itemId())
                .orElseThrow(() -> new ItemNotFoundByIdException(request.itemId()));

        UserDto userDto = (UserDto) userClient.getUserByTelegramId(request.userTelegramId()).getBody();
        if (userDto == null) throw new UserNotFoundByTelegramIdException(request.userTelegramId());
        Long toPay =  (long) (item.getPrice() * request.itemCount());

        if (userDto.getBalance() < toPay) throw new DeathInPovertyException(request.userTelegramId(), request.itemId(), request.itemCount());

        IncreaseUserBalanceRequest increaseUserBalanceRequest = new IncreaseUserBalanceRequest(userDto.getTelegramId(), -toPay);
        userClient.increaseBalance(increaseUserBalanceRequest);
        AddItemsRequest addRequest = new AddItemsRequest(request.userTelegramId(), request.itemId(), request.itemCount());
            userClient.addItems(addRequest);
    }
}
