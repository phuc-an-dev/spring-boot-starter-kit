package com.example.authenticationservice.global.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum Permission {
    USER_CREATE("user:create", "Create new user"),
    USER_READ("user:read", "Read user information"),
    USER_SELF_READ("user:self:read", "View own user information"),
    USER_UPDATE("user:update", "Update user information"),
    USER_DELETE("user:delete", "Delete user"),
    USER_FILTER("user:filter", "Filter and search users"),
    ORGANIZATION_ADD_USER("organization:add_user", "Add user to organization"),
    ORGANIZATION_REMOVE_USER("organization:remove_user", "Remove user from organization");

    String permission;
    String description;
}
