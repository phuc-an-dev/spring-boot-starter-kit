package com.example.authenticationservice.exception;

import com.example.authenticationservice.constant.ApplicationResponseCode;

public class EntityNotFoundException extends ApplicationException {
    public EntityNotFoundException(String message) {
        super(message, ApplicationResponseCode.ENTITY_NOT_FOUND);
    }
}
