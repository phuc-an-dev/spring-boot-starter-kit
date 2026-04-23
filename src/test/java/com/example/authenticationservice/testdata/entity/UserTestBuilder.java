package com.example.authenticationservice.testdata.entity;

import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.testdata.constant.TestConstants;
import com.example.authenticationservice.user.User;

public class UserTestBuilder {
    private String id;
    private final String email = TestConstants.VALID_EMAIL;
    private String password = TestConstants.VALID_PASSWORD;
    private boolean isVerified = false;
    private Role role = Role.USER;
    private String organizationId;

    public static UserTestBuilder aUser() {
        return new UserTestBuilder();
    }

    public UserTestBuilder withId() {
        this.id = TestConstants.USER_ID;
        return this;
    }

    public UserTestBuilder withEncodedPassword() {
        this.password = TestConstants.ENCODED_PASSWORD;
        return this;
    }

    public UserTestBuilder verified() {
        this.isVerified = true;
        return this;
    }

    public UserTestBuilder withUserRole() {
        this.role = Role.USER;
        return this;
    }

    public UserTestBuilder withOrganizationId(String orgId) {
        this.organizationId = orgId;
        return this;
    }

    public UserTestBuilder withManagerRole() {
        this.role = Role.MANAGER;
        return this;
    }

    public User build() {
        return User.builder()
                .id(id)
                .email(email)
                .password(password)
                .isVerified(isVerified)
                .role(role)
                .organizationId(organizationId)
                .build();
    }
}
