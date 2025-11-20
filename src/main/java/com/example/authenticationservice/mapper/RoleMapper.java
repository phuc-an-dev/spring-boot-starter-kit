package com.example.authenticationservice.mapper;

import com.example.authenticationservice.dto.request.RoleRequest;
import com.example.authenticationservice.dto.response.RoleResponse;
import com.example.authenticationservice.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest roleRequest);

    RoleResponse toRoleResponse(Role role);
}
