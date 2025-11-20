package com.example.authenticationservice.service;

import com.example.authenticationservice.constant.RoleConstants;
import com.example.authenticationservice.dto.request.PermissionRequest;
import com.example.authenticationservice.dto.request.filter.PermissionQueryRequest;
import com.example.authenticationservice.dto.response.PageResponse;
import com.example.authenticationservice.dto.response.PermissionResponse;
import com.example.authenticationservice.entity.Permission;
import com.example.authenticationservice.entity.Role;
import com.example.authenticationservice.exception.EntityNotFoundException;
import com.example.authenticationservice.mapper.PermissionMapper;
import com.example.authenticationservice.repository.PermissionRepository;
import com.example.authenticationservice.repository.RoleRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionService {
    PermissionRepository permissionRepository;
    PermissionMapper permissionMapper;
    RoleRepository roleRepository;

    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<Permission> filter(PermissionQueryRequest permissionQueryRequest) {
        Specification<Permission> spec = permissionQueryRequest.build();
        Pageable pageable = permissionQueryRequest.getPageable();
        Page<Permission> permissionPage = permissionRepository.findAll(spec, pageable);
        return new PageResponse<>(permissionPage);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public PermissionResponse save(PermissionRequest permissionRequest) {
        // Save permission
        Permission permission = permissionMapper.toPermission(permissionRequest);
        permission = permissionRepository.save(permission);
        // Save permission to ADMIN role
        Role adminRole = roleRepository.findById(RoleConstants.ROLE_ADMIN).orElseThrow(() -> new EntityNotFoundException("Admin role not found"));
        Set<Permission> permissions = adminRole.getPermissions();
        if (CollectionUtils.isEmpty(permissions)) {
            permissions = new HashSet<>();
            adminRole.setPermissions(permissions);
        }
        permissions.add(permission);
        roleRepository.save(adminRole);
        // Return permission response
        return permissionMapper.toPermissionResponse(permission);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(PermissionRequest permissionRequest) {
        String permissionName = permissionRequest.getName();
        Permission permission = permissionRepository.findById(permissionName)
                .orElseThrow(() -> new EntityNotFoundException("Permission not found: " + permissionName));
        permissionRepository.delete(permission);
    }
}
