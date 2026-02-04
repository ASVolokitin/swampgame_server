package com.swampgame.game.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LobbyPassId implements Serializable {

    @Column(name = "lobby_id")
    private Long lobbyId;

    @Column(name = "lobby_hash", length = 255)
    private String lobbyHash;
}