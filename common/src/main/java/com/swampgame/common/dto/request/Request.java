package com.swampgame.common.dto.request;


import java.time.Instant;

public interface Request {
    
    final Instant timestamp = Instant.now();
}
