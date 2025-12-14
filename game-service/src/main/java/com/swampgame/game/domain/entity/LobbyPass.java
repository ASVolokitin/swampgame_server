package com.swampgame.game.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "lobby_pass")
public class LobbyPass {

    @EmbeddedId
    private LobbyPassId id;

    @MapsId("lobbyId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "lobby_id", 
        nullable = false
    )
    private Lobby lobby;

    public LobbyPass(String lobbyHash, Lobby lobby) {
        this.id = new LobbyPassId(lobby.getId(), lobbyHash);
        this.lobby = lobby;
    }

}