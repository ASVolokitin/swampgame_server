package com.swampgame.user_service.feign;

import com.swampgame.user_service.model.Item;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "${shop-service.name}", url = "${shop-service.url:}", path = "/api/shop/items")
public interface IShopClient {

    @GetMapping("/")
    ResponseEntity<?> getAllItems();

    @GetMapping("/{id}")
    public ResponseEntity<Item> getItemById(@PathVariable Long id);

}
