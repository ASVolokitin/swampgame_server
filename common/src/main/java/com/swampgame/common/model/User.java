package com.swampgame.common.model;

import java.util.List;

import lombok.Data;

@Data
public class User {
    Long id;
    Long telegramId;
    String username;
    Integer level;
    Integer xp;
    List<User> friends;
}
