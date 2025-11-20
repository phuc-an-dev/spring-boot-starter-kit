package com.example.authenticationservice.controller;

import com.example.authenticationservice.dto.request.UserRequest;
import com.example.authenticationservice.dto.response.SuccessApiResponse;
import com.example.authenticationservice.dto.response.UserResponse;
import com.example.authenticationservice.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;

    @PostMapping
    ResponseEntity<?> createUser(@RequestBody @Valid UserRequest userRequest) {
        UserResponse userResponse = userService.create(userRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>("User created successfully", userResponse));
    }

    @GetMapping
    ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(new SuccessApiResponse<>(userService.getAllUsers()));
    }

    @GetMapping("/{userId}")
    ResponseEntity<?> getUserById(@NotBlank @PathVariable("userId") String id) {
        return ResponseEntity.ok(new SuccessApiResponse<>(userService.getUser(id)));
    }

    @GetMapping("/my-info")
    ResponseEntity<?> getMyInfo() {
        return ResponseEntity.ok(new SuccessApiResponse<>(userService.getMyInfo()));
    }

    @DeleteMapping("/{userId}")
    ResponseEntity<?> deleteUser(@PathVariable("userId") String id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(new SuccessApiResponse<>("User deleted successfully"));
    }
}
