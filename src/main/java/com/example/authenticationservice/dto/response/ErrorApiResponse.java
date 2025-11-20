package com.example.authenticationservice.dto.response;

import com.example.authenticationservice.constant.ApplicationResponseCode;
import com.example.authenticationservice.exception.ApplicationException;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@JsonInclude(JsonInclude.Include.NON_NULL)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ErrorApiResponse<T> extends ApiResponse {
    @Builder.Default
    int errorCode = ApplicationResponseCode.UNKNOWN_ERROR;
    T errors;

    public ErrorApiResponse (ApplicationException ex) {
        super(ex.getMessage(), false);
        this.errorCode = ex.getCode();
    }

    public ErrorApiResponse (String message) {
        super(message);
    }
}
