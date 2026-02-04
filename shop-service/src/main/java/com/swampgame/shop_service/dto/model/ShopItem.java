package com.swampgame.shop_service.dto.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Entity
@Table(name = "shop_items")
public class ShopItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private String title;

    private String description;

    @ManyToOne
    @JoinColumn(name = "item_id")
    @NotNull
    private Item item;

    @Column(name = "item_count")
    @NotNull
    private Integer itemCount;

    @Column(name = "total_price")
    @NotNull
    private Integer totalPrice;

}