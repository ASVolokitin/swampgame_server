package com.swampgame.auth_service.dto;

import lombok.Data;

@Data
public class AuthResponse {
  private long userId;
  private long telegramId;

  private String jwt;
}
