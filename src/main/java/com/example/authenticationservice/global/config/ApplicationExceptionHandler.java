package com.example.authenticationservice.global.config;

import com.example.authenticationservice.global.enums.ErrorCode;
import com.example.authenticationservice.global.exception.ApplicationException;
import com.example.authenticationservice.global.response.ErrorApiResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
@Slf4j
public class ApplicationExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Map<String, String> errorMap = new HashMap<>();
        for (org.springframework.validation.FieldError error :
                ex.getBindingResult().getFieldErrors()) {
            errorMap.put(error.getField(), error.getDefaultMessage());
        }
        String firstMessage = errorMap.values().iterator().next();
        log.error("Validation error: {}", firstMessage);
        ErrorApiResponse<?> response =
                ErrorApiResponse.<Map<String, String>>builder()
                        .errorCode(ErrorCode.VALIDATION_ERROR.getCode())
                        .message(firstMessage)
                        .errors(errorMap)
                        .success(false)
                        .build();
        return ResponseEntity.status(ErrorCode.VALIDATION_ERROR.getHttpStatus()).body(response);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<?> handleHttpMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex) {
        log.error("Unsupported media type: {}", ex.getMessage());
        ErrorApiResponse<?> response =
                ErrorApiResponse.builder()
                        .errorCode(ErrorCode.REQUEST_HANDLE_ERROR.getCode())
                        .message(ErrorCode.REQUEST_HANDLE_ERROR.getMessage())
                        .success(false)
                        .build();
        return ResponseEntity.status(ErrorCode.REQUEST_HANDLE_ERROR.getHttpStatus()).body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.error("Request body missing or unreadable: {}", ex.getMessage());
        ErrorApiResponse<?> response =
                ErrorApiResponse.builder()
                        .errorCode(ErrorCode.REQUEST_HANDLE_ERROR.getCode())
                        .message(ErrorCode.REQUEST_HANDLE_ERROR.getMessage())
                        .success(false)
                        .build();
        return ResponseEntity.status(ErrorCode.REQUEST_HANDLE_ERROR.getHttpStatus()).body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> errorMap = new HashMap<>();
        for (jakarta.validation.ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String field = violation.getPropertyPath().toString();
            errorMap.put(field, violation.getMessage());
        }
        String firstMessage = errorMap.values().iterator().next();
        log.error("Constraint violation: {}", firstMessage);
        ErrorApiResponse<?> response =
                ErrorApiResponse.<Map<String, String>>builder()
                        .errorCode(ErrorCode.VALIDATION_ERROR.getCode())
                        .message(firstMessage)
                        .errors(errorMap)
                        .success(false)
                        .build();
        return ResponseEntity.status(ErrorCode.VALIDATION_ERROR.getHttpStatus()).body(response);
    }

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<?> handleApplicationException(ApplicationException ex) {
        log.error("Application exception [{}]: {}", ex.getErrorCode(), ex.getMessage());
        ErrorApiResponse<?> response = new ErrorApiResponse<>(ex);
        return ResponseEntity.status(ex.getErrorCode().getHttpStatus()).body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDeniedException(AccessDeniedException ex) {
        log.error("Access denied: {}", ex.getMessage());
        ErrorApiResponse<?> response =
                ErrorApiResponse.builder()
                        .errorCode(ErrorCode.AUTHENTICATION_PERMISSION_DENIED.getCode())
                        .message(ErrorCode.AUTHENTICATION_PERMISSION_DENIED.getMessage())
                        .success(false)
                        .build();
        return ResponseEntity.status(ErrorCode.AUTHENTICATION_PERMISSION_DENIED.getHttpStatus())
                .body(response);
    }

    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<?> handleSpringAuthenticationException(
            org.springframework.security.core.AuthenticationException ex) {
        log.error("Authentication failed: {}", ex.getMessage());
        ErrorApiResponse<?> response =
                ErrorApiResponse.builder()
                        .errorCode(ErrorCode.UNAUTHORIZED.getCode())
                        .message(ErrorCode.UNAUTHORIZED.getMessage())
                        .success(false)
                        .build();
        return ResponseEntity.status(ErrorCode.UNAUTHORIZED.getHttpStatus()).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        ErrorApiResponse<?> response =
                ErrorApiResponse.builder()
                        .errorCode(ErrorCode.UNKNOWN_ERROR.getCode())
                        .message(ErrorCode.UNKNOWN_ERROR.getMessage())
                        .success(false)
                        .build();
        return ResponseEntity.status(ErrorCode.UNKNOWN_ERROR.getHttpStatus()).body(response);
    }
}
