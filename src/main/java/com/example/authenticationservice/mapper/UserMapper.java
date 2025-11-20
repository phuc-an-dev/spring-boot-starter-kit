package com.example.authenticationservice.mapper;

import com.example.authenticationservice.dto.request.UserRequest;
import com.example.authenticationservice.dto.response.UserResponse;
import com.example.authenticationservice.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "isVerified", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    @Mapping(target = "roles", ignore = true)
    User toUser(UserRequest userRequest);

    UserResponse toUserResponse(User user);

}
