package com.swampgame.shop_service.feign;

import com.swampgame.common.dto.request.inventory.AddItemsRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "${user-service.name}", url = "${user-service.url:}", path = "/api/users/inventory")
public interface IUserInventoryClient {

    @PostMapping("/add")
    public ResponseEntity<?> addItems(@Valid @RequestBody AddItemsRequest request);
}
