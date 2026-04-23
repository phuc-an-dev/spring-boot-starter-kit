package com.example.authenticationservice.global.response;

import com.example.authenticationservice.global.enums.ErrorCode;
import com.example.authenticationservice.global.exception.ApplicationException;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@JsonInclude(JsonInclude.Include.NON_NULL)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ErrorApiResponse<T> extends ApiResponse {
    @Builder.Default
    int errorCode = ErrorCode.UNKNOWN_ERROR.getCode();
    T errors;

    public ErrorApiResponse(ApplicationException ex) {
        super(ex.getMessage(), false);
        this.errorCode = ex.getErrorCode().getCode();
    }

    public ErrorApiResponse(String message) {
        super(message);
        this.errorCode = ErrorCode.UNKNOWN_ERROR.getCode();
    }
}
