package com.swampgame.common.exception;

import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

@Component
public abstract class AbstractErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        switch (response.status()) {
            case 400:
                return new BadRequestException("Incorrect request: " + methodKey);
            case 404:
                return new ServiceNotFoundException(methodKey);
            case 500:
                return new InternalServerErrorException("Something went wrong on the server side: " + methodKey);
            default:
                return defaultDecoder.decode(methodKey, response);
        }
    }

    protected Exception handleSpecificClientErrors(String methodKey, Response response) {
        return defaultDecoder.decode(methodKey, response);
    }
    
}
