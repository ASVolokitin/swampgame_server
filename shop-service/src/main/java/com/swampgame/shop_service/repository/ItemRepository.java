package com.swampgame.shop_service.repository;

import com.swampgame.shop_service.dto.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long>{

}
