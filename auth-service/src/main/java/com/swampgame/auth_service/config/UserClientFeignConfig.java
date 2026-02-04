package com.swampgame.auth_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.swampgame.auth_service.component.UserClientErrorDecoder;

import feign.codec.ErrorDecoder;

@Configuration
public class UserClientFeignConfig {
    @Bean
    public ErrorDecoder errorDecoder() {
        return new UserClientErrorDecoder();
    }
}