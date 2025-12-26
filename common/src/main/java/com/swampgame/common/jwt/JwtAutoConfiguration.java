package com.swampgame.common.jwt;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtAutoConfiguration {

  @Bean
  public JwtService jwtService(
      @Value("${jwt.secret}") String secret) {
    return new JwtService(secret);
  }
}
