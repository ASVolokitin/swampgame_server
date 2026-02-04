package com.swampgame.user_service.model;

import com.swampgame.user_service.dto.FriendshipDto;
import com.swampgame.user_service.enums.FriendshipStatus;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Data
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
                this.requester.getId(),
                this.addressee.getId(),
                this.status.name(),
                this.createdAt);
    }

}
