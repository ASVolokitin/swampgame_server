package com.swampgame.user_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class InventoryItemId implements Serializable {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "item_id")
    private Long itemId;

}