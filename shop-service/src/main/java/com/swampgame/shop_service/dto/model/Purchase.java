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

import java.time.Instant;

@Data
@Entity
@Table(name = "purchases")
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "shop_item_id")
    @NotNull
    private ShopItem shopItem;

    @Column(nullable = false)
    private Integer count;

    @Column(name = "total_price")
    @NotNull
    private Long totalPrice;

    @Column(name = "completed_at")
    @NotNull
    private Instant completedAt = Instant.now();

}