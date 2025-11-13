package com.swampgame.shop_service.exception;

import com.swampgame.common.exception.ResourceNotFoundByIdException;

public class ItemNotFoundByIdException extends ResourceNotFoundByIdException {

    public ItemNotFoundByIdException(Number id) {
        super(id, String.format("Item not found with id %s", id));
    }
}
