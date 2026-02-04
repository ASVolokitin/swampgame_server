package com.swampgame.user_service.repository;

import com.swampgame.user_service.model.SharedInventoryItem;
import com.swampgame.user_service.model.SharedInventoryItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SharedInventoryRepository extends JpaRepository<SharedInventoryItem, SharedInventoryItemId>{

     Optional<SharedInventoryItem> findByOwnerIdAndFriendIdAndItemId(Long ownerId, Long friendId, Long itemId);

     List<SharedInventoryItem> findAllByOwnerIdAndItemId(Long ownerId, Long itemId);


    
}