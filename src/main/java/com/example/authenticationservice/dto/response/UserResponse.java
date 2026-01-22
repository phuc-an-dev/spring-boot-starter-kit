package com.example.authenticationservice.dto.response;

import com.example.authenticationservice.enums.Permission;
import com.example.authenticationservice.enums.Role;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    String id;
    String email;
    Role role;
    Set<Permission> permissionSet;
}
