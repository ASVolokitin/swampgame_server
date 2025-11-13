package com.swampgame.user_service.model;

import jakarta.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;

@Data
@Embeddable
public class SharedInventoryItemId implements Serializable {
    private Long ownerId;
    private Long friendId;
    private Long itemId;
}