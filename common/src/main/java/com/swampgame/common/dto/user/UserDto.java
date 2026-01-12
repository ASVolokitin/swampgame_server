package com.swampgame.common.dto.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private Long telegramId;
    private String username;
    private Integer level;
    private Integer xp;
    private Long balance;
    private String photoUrl;
}