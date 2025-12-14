package com.swampgame.game.domain.entity;

import com.swampgame.game.domain.dto.FriendshipDto;
import com.swampgame.game.enums.FriendshipStatus;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "friendships")
public class Friendship {

    @EmbeddedId
    private FriendshipId id;

    @ManyToOne
    @MapsId("requesterId")
    @JoinColumn(name = "requester_id")
    private User requester;

    @ManyToOne
    @MapsId("addresseeId")
    @JoinColumn(name = "addressee_id")
    private User addressee;

    @Enumerated(EnumType.STRING)
    private FriendshipStatus status = FriendshipStatus.PENDING;

    private final Instant createdAt = Instant.now();

    public Friendship(User requester, User addressee) {
        this.requester = requester;
        this.addressee = addressee;
        this.id = new FriendshipId(requester.getId(), addressee.getId());
    }

    public FriendshipDto toDto() {
    return new FriendshipDto(
            this.requester.getTelegramId(),
            this.addressee.getTelegramId(),
            this.status.name(),
            this.createdAt
    );
}
}
