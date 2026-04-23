package com.example.authenticationservice.global.enums;

import static com.example.authenticationservice.global.enums.Permission.*;

import java.util.Set;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum Role {
    USER(Set.of(USER_SELF_READ, USER_UPDATE)),
    MANAGER(
            Set.of(
                    USER_CREATE,
                    USER_READ,
                    USER_UPDATE,
                    USER_FILTER,
                    ORGANIZATION_ADD_USER,
                    ORGANIZATION_REMOVE_USER)),
    ADMIN(Set.of(Permission.values()));
    Set<Permission> permissionSet;
}
