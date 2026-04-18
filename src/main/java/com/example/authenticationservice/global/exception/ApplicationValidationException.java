package com.example.authenticationservice.global.exception;

import com.example.authenticationservice.global.enums.ErrorCode;

public class ApplicationValidationException extends ApplicationException {
    public ApplicationValidationException(String message) {
        super(ErrorCode.VALIDATION_ERROR, message);
    }
}
