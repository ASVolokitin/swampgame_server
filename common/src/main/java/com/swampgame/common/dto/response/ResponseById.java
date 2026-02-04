package com.swampgame.common.dto.response;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;

@Data
@EqualsAndHashCode(callSuper=false)
public class ResponseById extends Response {
    Number entityId;
    String message;
    Instant timestamp;

    public ResponseById(Number entityId, String message) {
        super(message);
        this.entityId = entityId;
    }
}