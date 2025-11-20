package com.example.authenticationservice.mapper;

import com.example.authenticationservice.dto.request.PermissionRequest;
import com.example.authenticationservice.dto.response.PermissionResponse;
import com.example.authenticationservice.entity.Permission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest permissionRequest);
    PermissionResponse toPermissionResponse(Permission permission);
}
