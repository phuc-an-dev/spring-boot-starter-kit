package com.example.authenticationservice.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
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
