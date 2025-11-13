package com.swampgame.user_service.repository;

import com.swampgame.user_service.model.SharedInventoryItem;
import com.swampgame.user_service.model.SharedInventoryItemId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SharedInventoryRepository extends JpaRepository<SharedInventoryItem, SharedInventoryItemId>{

    
}