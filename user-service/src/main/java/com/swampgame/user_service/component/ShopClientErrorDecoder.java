package com.swampgame.user_service.component;

import com.swampgame.common.exception.ResourceNotFoundByEntityTypeException;
import com.swampgame.common.exception.ResourceNotFoundException;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

@Component
public class ShopClientErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String s, Response response) {
            if (response.status() == 404) {
                return new ResourceNotFoundByEntityTypeException(s, s);
            }
            return defaultDecoder.decode(s, response);
    }
}
