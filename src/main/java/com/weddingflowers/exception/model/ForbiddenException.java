package com.weddingflowers.exception.model;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends APIException {
    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
