package com.example.authenticationservice.global.config;

import com.example.authenticationservice.global.enums.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserContext {
    private final String userId;
    private final String email;
    private final String orgId;
    private final Role role;
}
