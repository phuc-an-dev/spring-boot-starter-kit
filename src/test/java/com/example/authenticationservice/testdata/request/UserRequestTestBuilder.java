package com.example.authenticationservice.testdata.request;

import com.example.authenticationservice.dto.request.UserRequest;
import com.example.authenticationservice.testdata.constant.TestConstants;

public class UserRequestTestBuilder {
    private String email = TestConstants.VALID_EMAIL;
    private String password = TestConstants.VALID_PASSWORD;

    public static UserRequestTestBuilder aValidUserRequest() {
        return new UserRequestTestBuilder();
    }

    public UserRequest build() {
        return UserRequest.builder().email(email).password(password).build();
    }
}
