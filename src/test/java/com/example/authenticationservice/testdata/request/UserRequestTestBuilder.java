package com.example.authenticationservice.testdata.request;

import com.example.authenticationservice.testdata.constant.TestConstants;
import com.example.authenticationservice.user.dto.UserRequest;

public class UserRequestTestBuilder {
    private final String email = TestConstants.VALID_EMAIL;
    private final String password = TestConstants.VALID_PASSWORD;

    public static UserRequestTestBuilder aValidUserRequest() {
        return new UserRequestTestBuilder();
    }

    public UserRequest build() {
        return UserRequest.builder().email(email).password(password).build();
    }
}
