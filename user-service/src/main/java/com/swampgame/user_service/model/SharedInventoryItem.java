package com.swampgame.user_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
@Entity
@Table(name = "shared_items")
public class SharedInventoryItem {
    @EmbeddedId
    private SharedInventoryItemId id;

    @MapsId("ownerId")
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    @MapsId("friendId")
    @ManyToOne
    @JoinColumn(name = "friend_id")
    private User friend;

    @MapsId("itemId")
    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;

    @Min(value = 0)
    @Column(name = "item_count")
    private Integer itemCount;
}