package com.example.authenticationservice.service;

import com.example.authenticationservice.dto.request.RoleRequest;
import com.example.authenticationservice.dto.request.filter.RoleQueryRequest;
import com.example.authenticationservice.dto.response.PageResponse;
import com.example.authenticationservice.dto.response.RoleResponse;
import com.example.authenticationservice.entity.Permission;
import com.example.authenticationservice.entity.Role;
import com.example.authenticationservice.exception.EntityNotFoundException;
import com.example.authenticationservice.mapper.RoleMapper;
import com.example.authenticationservice.repository.PermissionRepository;
import com.example.authenticationservice.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleService {
    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    RoleMapper roleMapper;

    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<RoleResponse> filter(RoleQueryRequest roleQueryRequest) {
        Specification<Role> spec = roleQueryRequest.build();
        Pageable pageable = roleQueryRequest.getPageable();
        Page<Role> rolePage = roleRepository.findAll(spec, pageable);
        return PageResponse.from(rolePage, roleMapper::toRoleResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse save(RoleRequest roleRequest) {
        List<Permission> permissionList = permissionRepository.findAllById(roleRequest.getPermissions());
        Set<Permission> permissions = new HashSet<>(permissionList);
        Role role = roleMapper.toRole(roleRequest);
        role.setPermissions(permissions);
        role = roleRepository.save(role);
        return roleMapper.toRoleResponse(role);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(RoleRequest roleRequest) {
        String roleName = roleRequest.getName();
        Role role = roleRepository.findById(roleName)
                .orElseThrow(() -> new EntityNotFoundException("Role not found with name: " + roleName));
        roleRepository.delete(role);
    }
}
