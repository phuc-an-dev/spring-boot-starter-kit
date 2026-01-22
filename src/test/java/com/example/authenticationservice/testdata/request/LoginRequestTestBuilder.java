package com.example.authenticationservice.testdata.request;

import com.example.authenticationservice.dto.request.LoginRequest;
import com.example.authenticationservice.testdata.constant.TestConstants;

public class LoginRequestTestBuilder {
    private String email = TestConstants.VALID_EMAIL;
    private String password = TestConstants.VALID_PASSWORD;

    public static LoginRequestTestBuilder aValidLoginRequest() {
        return new LoginRequestTestBuilder();
    }

    public LoginRequestTestBuilder withNonExistentEmail() {
        this.email = TestConstants.NON_EXISTENT_EMAIL;
        return this;
    }

    public LoginRequestTestBuilder withInvalidPassword() {
        this.password = TestConstants.INVALID_PASSWORD;
        return this;
    }

    public LoginRequest build() {
        return LoginRequest.builder()
                .email(email)
                .password(password)
                .build();
    }
}
