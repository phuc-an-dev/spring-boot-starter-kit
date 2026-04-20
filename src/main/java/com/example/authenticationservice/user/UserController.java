package com.example.authenticationservice.user;

import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.user.dto.UserRequest;
import com.example.authenticationservice.global.response.SuccessApiResponse;
import com.example.authenticationservice.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
    ResponseEntity<?> getAllUsers(@PageableDefault(size = 20) Pageable pageable) {
        PageResponse<UserResponse> page = userService.getAllUsers(pageable);
        return ResponseEntity.ok(new SuccessApiResponse<>(page));
    }

    @GetMapping("/{userId}")
    ResponseEntity<?> getUserById(@PathVariable("userId") String id) {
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
