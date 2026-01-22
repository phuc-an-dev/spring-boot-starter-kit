package com.example.authenticationservice.testdata.response;

import com.example.authenticationservice.dto.response.LoginResponse;
import com.example.authenticationservice.testdata.constant.TestConstants;

public class LoginResponseTestBuilder {
    private boolean authenticated = true;
    private String token = TestConstants.ACCESS_TOKEN;

    public static LoginResponseTestBuilder aValidLoginResponse() {
        return new LoginResponseTestBuilder();
    }

    public LoginResponse build() {
        return LoginResponse.builder()
                .authenticated(authenticated)
                .token(token)
                .build();
    }
}
