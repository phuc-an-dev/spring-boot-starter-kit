package com.example.authenticationservice.global.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@JsonInclude(JsonInclude.Include.NON_NULL)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SuccessApiResponse<T> extends ApiResponse {
    T data;

    public SuccessApiResponse() {
        super("Success", true);
    }

    public SuccessApiResponse(T data) {
        super("Success", true);
        this.data = data;
    }

    public SuccessApiResponse(String message, T data) {
        super(message, true);
        this.data = data;
    }
}
