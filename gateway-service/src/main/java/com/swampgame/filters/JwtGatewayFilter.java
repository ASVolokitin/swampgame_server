package com.swampgame.filters;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.swampgame.common.jwt.JwtService;
import com.swampgame.common.jwt.models.JwtPayload;

import reactor.core.publisher.Mono;

@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {

  private final JwtService jwtService;

  public JwtGatewayFilter(JwtService jwtService) {
    System.out.println("filter init");
    this.jwtService = jwtService;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String path = exchange.getRequest().getPath().value();
    System.out.println("global jwt filter");
    System.out.println("path: " + path);

    if (true || path.startsWith("/auth") || path.startsWith("/actuator")) { // FIXME
      return chain.filter(exchange);
    }

    String authHeader = exchange.getRequest()
        .getHeaders()
        .getFirst(HttpHeaders.AUTHORIZATION);

    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      return exchange.getResponse().setComplete();
    }

    try {
      System.out.println("validating jwt: " + authHeader);
      JwtPayload payload = jwtService.parseAndValidate(authHeader.substring(7));

      System.out.println("jwt ok: " + payload);

      ServerHttpRequest request = exchange.getRequest()
          .mutate()
          .header("X-User-Id", payload.getId().toString())
          .build();

      return chain.filter(exchange.mutate().request(request).build());

    } catch (Exception e) {
      System.out.println("jwt error: " + e.getMessage());
      exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      return exchange.getResponse().setComplete();
    }
  }

  @Override
  public int getOrder() {
    return -1;
  }
}
