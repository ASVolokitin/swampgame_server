package com.swampgame.common.jwt;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swampgame.common.jwt.models.JwtPayload;
import com.swampgame.common.jwt.models.TelegramUserDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class JwtService {

  private final SecretKey key;
  private final ObjectMapper mapper = new ObjectMapper();

  public JwtService(@Value("${jwt.secret}") String secret) {
    byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
    this.key = Keys.hmacShaKeyFor(keyBytes);
  }

  public String issue(JwtPayload payload) {
    try {
      @SuppressWarnings("unchecked")
      Map<String, Object> customClaims = mapper.convertValue(payload, Map.class);

      Map<String, Object> allClaims = new HashMap<>(customClaims);

      long now = System.currentTimeMillis();
      allClaims.put(Claims.ISSUED_AT, new Date(now));
      allClaims.put(Claims.EXPIRATION, new Date(now + 60 * 60 * 1000)); // 1hr ; in milliseconds

      return Jwts.builder()
          .claims(allClaims)
          .signWith(key, Jwts.SIG.HS256)
          .compact();
    } catch (Exception e) {
      throw new RuntimeException("Failed to issue JWT", e);
    }
  }

  public JwtPayload parseAndValidate(String token) {
    try {
      Claims claims = Jwts.parser()
          .verifyWith(key)
          .build()
          .parseSignedClaims(token)
          .getPayload();

      return mapper.convertValue(claims, JwtPayload.class);

    } catch (ExpiredJwtException e) {
      throw new JWTException("JWT expired", e);
    } catch (io.jsonwebtoken.JwtException e) {
      throw new JWTException("Invalid JWT", e);
    } catch (Exception e) {
      System.out.println(e.getMessage());
      System.out.println(e.getCause());
      throw new JWTException("Failed to parse JWT", e);
    }
  }

    public <T> T getClaim(String token, String key, Class<T> className) {
    try {
      Claims claims = Jwts.parser()
          .verifyWith(this.key)
          .build()
          .parseSignedClaims(token)
          .getPayload();
      
      Object value = claims.get(key);
      if (value == null) {
        return null;
      }
      
      if (className.isInstance(value)) {
        return className.cast(value);
      }
      
      return mapper.convertValue(value, className);
      
    } catch (ExpiredJwtException e) {
      throw new JWTException("JWT expired", e);
    } catch (io.jsonwebtoken.JwtException e) {
      throw new JWTException("Invalid JWT", e);
    } catch (Exception e) {
      throw new JWTException("Failed to get claim from JWT", e);
    }
  }

  public Long getUserId(String token) {
    return getClaim(token, "id", Long.class);
  }

  public TelegramUserDto getTelegramUser(String token) {
    return getClaim(token, "telegramUser", TelegramUserDto.class);
  }


}