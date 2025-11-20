package com.example.authenticationservice.exception;

import com.example.authenticationservice.constant.ApplicationResponseCode;

public class ApplicationValidationException extends ApplicationException {
    public ApplicationValidationException(String message) {
        super(message, ApplicationResponseCode.VALIDATION_ERROR);
    }
}
