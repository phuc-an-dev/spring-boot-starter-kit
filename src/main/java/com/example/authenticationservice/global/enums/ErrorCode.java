package com.example.authenticationservice.global.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // System errors
    UNKNOWN_ERROR(99, "Unknown error occurred", HttpStatus.INTERNAL_SERVER_ERROR),
    METHOD_ARGUMENT_ERROR(100, "Method argument not valid", HttpStatus.BAD_REQUEST),
    PERSISTENCE_ERROR(101, "Database error occurred", HttpStatus.INTERNAL_SERVER_ERROR),
    VALIDATION_ERROR(102, "Validation failed", HttpStatus.BAD_REQUEST),
    ENTITY_NOT_FOUND(103, "Entity not found", HttpStatus.NOT_FOUND),
    REQUEST_HANDLE_ERROR(104, "Request body is missing or malformed", HttpStatus.BAD_REQUEST),

    // Token errors
    GENERATE_TOKEN_ERROR(200, "Error generating token", HttpStatus.INTERNAL_SERVER_ERROR),
    REFRESH_TOKEN_INVALID(204, "Refresh token is invalid or expired", HttpStatus.UNAUTHORIZED),

    // Verification errors
    VERIFICATION_CODE_INVALID(201, "Verification code is invalid", HttpStatus.BAD_REQUEST),
    VERIFICATION_CODE_EXPIRED(202, "Verification code is expired", HttpStatus.BAD_REQUEST),
    EMAIL_ALREADY_VERIFIED(203, "Email is already verified", HttpStatus.BAD_REQUEST),

    // Authentication errors
    AUTHENTICATION_EMAIL_NOT_FOUND(1001, "User not found with this email", HttpStatus.NOT_FOUND),
    AUTHENTICATION_EMAIL_ALREADY_EXISTS(1002, "Email already existed", HttpStatus.CONFLICT),
    AUTHENTICATION_PASSWORD_INCORRECT(1003, "Password incorrect", HttpStatus.UNAUTHORIZED),
    AUTHENTICATION_PASSWORD_NOT_MATCHED(1004, "Password does not match", HttpStatus.UNAUTHORIZED),
    AUTHENTICATION_PERMISSION_DENIED(1005, "Permission denied", HttpStatus.FORBIDDEN),
    AUTHENTICATION_ACCOUNT_NOT_VERIFIED(1006, "Account is not verified", HttpStatus.FORBIDDEN),
    UNAUTHORIZED(1007, "Unauthorized", HttpStatus.UNAUTHORIZED),
    MISSING_CLAIM(1008, "Essential claim is missing in token", HttpStatus.UNAUTHORIZED),

    // S3 errors
    S3_OPERATION_ERROR(3001, "S3 operation failed", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;
}
