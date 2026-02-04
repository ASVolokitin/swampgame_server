package com.swampgame.shop_service.exception;

public class DeathInPovertyException extends RuntimeException {

    public DeathInPovertyException(Long userTelegramId, Long itemId, Integer itemCount) {
        super(String.format("User %d does not have enough money to buy %d of item with id %d", userTelegramId, itemCount, itemId));
    }
    
}
