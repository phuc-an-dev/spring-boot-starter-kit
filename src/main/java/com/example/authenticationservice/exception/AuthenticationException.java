package com.example.authenticationservice.exception;

import com.example.authenticationservice.constant.ApplicationResponseCode;

public class AuthenticationException extends ApplicationException {
    public AuthenticationException(String message) {
        super(message, ApplicationResponseCode.ENTITY_NOT_FOUND);
    }
}
