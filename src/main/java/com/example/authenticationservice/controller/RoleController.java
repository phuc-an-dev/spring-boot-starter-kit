package com.example.authenticationservice.controller;

import com.example.authenticationservice.dto.request.RoleRequest;
import com.example.authenticationservice.dto.request.filter.RoleQueryRequest;
import com.example.authenticationservice.dto.response.PageResponse;
import com.example.authenticationservice.dto.response.RoleResponse;
import com.example.authenticationservice.dto.response.SuccessApiResponse;
import com.example.authenticationservice.service.RoleService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleController {
    RoleService roleService;

    @GetMapping
    public ResponseEntity<?> filter(RoleQueryRequest roleQueryRequest) {
        PageResponse<RoleResponse> rolePageResponse = roleService.filter(roleQueryRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>(rolePageResponse));
    }

    @PostMapping
    public ResponseEntity<?> save(@RequestBody @Valid RoleRequest roleRequest) {
        RoleResponse roleResponse = roleService.save(roleRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>(roleResponse));
    }

    @DeleteMapping
    public ResponseEntity<?> delete(@RequestBody RoleRequest roleRequest) {
        roleService.delete(roleRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>());
    }
}
