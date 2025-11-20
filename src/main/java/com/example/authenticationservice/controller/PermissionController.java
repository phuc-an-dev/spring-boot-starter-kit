package com.example.authenticationservice.controller;

import com.example.authenticationservice.dto.request.PermissionRequest;
import com.example.authenticationservice.dto.request.filter.PermissionQueryRequest;
import com.example.authenticationservice.dto.response.PageResponse;
import com.example.authenticationservice.dto.response.PermissionResponse;
import com.example.authenticationservice.dto.response.SuccessApiResponse;
import com.example.authenticationservice.entity.Permission;
import com.example.authenticationservice.service.PermissionService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionController {
    PermissionService permissionService;

    @GetMapping
    public ResponseEntity<?> filter(PermissionQueryRequest permissionQueryRequest) {
        PageResponse<Permission> permissionPageResponse = permissionService.filter(permissionQueryRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>(permissionPageResponse));
    }

    @PostMapping
    public ResponseEntity<?> save(@RequestBody @Valid PermissionRequest permissionRequest) {
        PermissionResponse permissionResponse = permissionService.save(permissionRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>(permissionResponse));
    }

    @DeleteMapping
    public ResponseEntity<?> delete(@RequestBody @Valid PermissionRequest permissionRequest) {
        permissionService.delete(permissionRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>());
    }
}
