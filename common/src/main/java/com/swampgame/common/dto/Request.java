package com.swampgame.common.dto;


import java.time.Instant;

public interface Request {
    
    final Instant timestamp = Instant.now();
}
