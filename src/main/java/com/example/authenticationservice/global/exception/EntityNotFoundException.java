package com.example.authenticationservice.global.exception;

import com.example.authenticationservice.global.enums.ErrorCode;

public class EntityNotFoundException extends ApplicationException {
    public EntityNotFoundException(String message) {
        super(ErrorCode.ENTITY_NOT_FOUND, message);
    }
}
