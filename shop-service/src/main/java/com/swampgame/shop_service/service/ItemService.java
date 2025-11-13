package com.swampgame.shop_service.service;

import com.swampgame.common.exception.ResourceNotFoundByIdException;
import com.swampgame.shop_service.dto.model.Item;
import com.swampgame.shop_service.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    public Item getItemById(Long id) {
        return itemRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundByIdException("Shop item", id));
    
    }
}
