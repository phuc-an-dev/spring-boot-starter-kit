package com.example.authenticationservice.testdata.response;

import com.example.authenticationservice.global.enums.Permission;
import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.testdata.constant.TestConstants;
import com.example.authenticationservice.user.dto.UserResponse;
import java.util.Set;

public class UserResponseTestBuilder {
  private String id = TestConstants.USER_ID;
  private String email = TestConstants.VALID_EMAIL;
  private Role role = Role.USER;
  private Set<Permission> permissionSet = Role.USER.getPermissions();

  public static UserResponseTestBuilder aUserResponse() {
    return new UserResponseTestBuilder();
  }

  public UserResponse build() {
    return UserResponse.builder()
        .id(id)
        .email(email)
        .role(role)
        .permissionSet(permissionSet)
        .build();
  }
}
