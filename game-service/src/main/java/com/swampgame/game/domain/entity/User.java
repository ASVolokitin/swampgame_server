package com.swampgame.game.domain.entity;

import java.util.HashSet;
import java.util.Set;

import com.swampgame.common.dto.user.UserDto;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @NotNull
    @Min(value = 0)
    Long telegramId;

    @NotNull
    String username;

    String photoUrl = null;

    @Positive
    @NotNull
    Integer level;

    @Min(value = 0)
    @NotNull
    Integer xp;

    @Min(value = 0)
    Long balance;
    
    @OneToMany(mappedBy = "requester", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Friendship> sentFriendRequests = new HashSet<>();

    @OneToMany(mappedBy = "addressee", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Friendship> receivedFriendRequests = new HashSet<>();

    public User(Long telegramId, String username, Integer level, Integer xp, Long balance, String photoUrl) {
        this.telegramId = telegramId;
        this.username = username;
        this.level = level;
        this.xp = xp;
        this.balance = balance;
        this.photoUrl = photoUrl;
    }

    public UserDto toUserDto() {
        UserDto userDto = new UserDto(
            this.id,
            this.telegramId,
            this.username,
            this.level,
            this.xp,
            this.balance,
            this.photoUrl
        );

        return userDto;
    }
}
