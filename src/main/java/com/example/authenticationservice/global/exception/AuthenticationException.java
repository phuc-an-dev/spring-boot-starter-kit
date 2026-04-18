package com.example.authenticationservice.global.exception;

import com.example.authenticationservice.global.enums.ErrorCode;

public class AuthenticationException extends ApplicationException {
    public AuthenticationException(ErrorCode errorCode) {
        super(errorCode);
    }

    public AuthenticationException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
