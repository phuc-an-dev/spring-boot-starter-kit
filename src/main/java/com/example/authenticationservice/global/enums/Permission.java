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
    ORGANIZATION_REMOVE_USER("organization:remove_user", "Remove user from organization"),
    REGION_CREATE("region:create", "Create new region"),
    REGION_READ("region:read", "Read region information"),
    REGION_UPDATE("region:update", "Update region information"),
    REGION_DELETE("region:delete", "Delete region"),
    REGION_FILTER("region:filter", "Filter and search regions"),
    SUB_REGION_CREATE("sub_region:create", "Create new sub-region"),
    SUB_REGION_READ("sub_region:read", "Read sub-region information"),
    SUB_REGION_UPDATE("sub_region:update", "Update sub-region information"),
    SUB_REGION_DELETE("sub_region:delete", "Delete sub-region"),
    SUB_REGION_FILTER("sub_region:filter", "Filter and search sub-regions");

    String permission;
    String description;
}
