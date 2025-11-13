package com.swampgame.user_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class SharedInventoryItemId implements Serializable {

    @Column(name = "owner_id")
    private Long ownerId;

    @Column(name = "friend_id")
    private Long friendId;

    @Column(name = "item_id")
    private Long itemId;
}