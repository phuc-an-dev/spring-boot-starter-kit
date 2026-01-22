package com.example.authenticationservice.mapper;

import com.example.authenticationservice.dto.request.UserRequest;
import com.example.authenticationservice.dto.response.UserResponse;
import com.example.authenticationservice.entity.User;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "isVerified", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    @Mapping(target = "role", ignore = true)
    User toUser(UserRequest userRequest);

//    @Mapping(target = "permissionSet", source = "role.permissions")
    UserResponse toUserResponse(User user);
}
