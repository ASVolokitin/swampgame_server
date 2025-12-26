package com.swampgame.common.jwt.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class JwtPayload {
  private Long id;
  private TelegramUserDto telegramUser;
}
