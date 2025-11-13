package com.swampgame.user_service.repository;

import com.swampgame.user_service.model.InventoryItem;
import com.swampgame.user_service.model.InventoryItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<InventoryItem, InventoryItemId> {

    Optional<InventoryItem> findByUserIdAndItemId(Long userId, Long itemId);
    List<InventoryItem> findAllByUserId(Long userId);

    
}
