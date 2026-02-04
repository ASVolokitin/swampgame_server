package com.swampgame.user_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Entity
@Table(name = "inventory_items")
public class InventoryItem {

    @EmbeddedId
    private InventoryItemId id;

    @MapsId("userId")
    @ManyToOne
    @JoinColumn(name = "user_id")
    @NotNull
    private User user;

    @MapsId("itemId")
    @ManyToOne
    @JoinColumn(name = "item_id")
    @NotNull
    private Item item;

    @Column(name = "item_count")
    @NotNull
    private Integer itemCount;

    public InventoryItem() {
        this.itemCount = 0;
    }

}