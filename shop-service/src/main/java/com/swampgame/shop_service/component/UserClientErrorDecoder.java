package com.swampgame.shop_service.component;

import com.swampgame.common.exception.AbstractErrorDecoder;
import com.swampgame.common.exception.ServiceNotFoundException;
import feign.Response;
import org.springframework.stereotype.Component;

@Component
public class UserClientErrorDecoder extends AbstractErrorDecoder {

    @Override
    protected Exception handleSpecificClientErrors(String methodKey, Response response) {
        if (response.status() == 404) {
            return new ServiceNotFoundException("User service not found: " + methodKey);
        }
        return super.handleSpecificClientErrors(methodKey, response);
    }
    
}
