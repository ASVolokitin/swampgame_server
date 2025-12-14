package com.swampgame.game.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "lobbies")
public class Lobby {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 64, nullable = false)
    @Size(max = 64)
    @NotNull
    private String name;

    @NotNull
    private Long hostUserId;

    @Column(name = "move_timeout", nullable = false)
    @Min(5)
    @Max(30)
    @NotNull
    private Integer moveTimeout;

    @Column(name = "capacity", nullable = false)
    @Min(3) 
    @Max(13)
    @NotNull
    private Integer capacity;

    @Column(name = "is_private", nullable = false)
    @NotNull
    private Boolean isPrivate = false;

}