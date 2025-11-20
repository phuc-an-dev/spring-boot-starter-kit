package com.example.authenticationservice.dto.request.filter;

import com.example.authenticationservice.entity.Permission;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PermissionQueryRequest extends AuthoritiesQueryRequest<Permission> {
}
