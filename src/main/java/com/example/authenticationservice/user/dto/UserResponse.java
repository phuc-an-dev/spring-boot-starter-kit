package com.example.authenticationservice.user.dto;

import com.example.authenticationservice.global.enums.Permission;
import com.example.authenticationservice.global.enums.Role;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    String id;
    String email;
    String organizationId;
    Role role;
    Set<Permission> permissionSet;
}
