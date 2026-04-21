package com.example.authenticationservice.user;

import com.example.authenticationservice.global.config.UserContext;
import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.global.response.SuccessApiResponse;
import com.example.authenticationservice.user.dto.EmployeeRequest;
import com.example.authenticationservice.user.dto.UpdateEmployeeRequest;
import com.example.authenticationservice.user.dto.UserRequest;
import com.example.authenticationservice.user.dto.UserResponse;
import com.example.authenticationservice.user.dto.filter.UserQueryRequest;
import jakarta.validation.Valid;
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
    ResponseEntity<?> getAllUsers(UserQueryRequest request, UserContext ctx) {
        PageResponse<UserResponse> page = userService.getAllUsers(request, ctx.getOrgId(), ctx.getRole());
        return ResponseEntity.ok(new SuccessApiResponse<>(page));
    }

    @PostMapping("/employees")
    ResponseEntity<?> createEmployee(@RequestBody @Valid EmployeeRequest request, UserContext ctx) {
        UserResponse response = userService.createEmployee(request, ctx.getOrgId());
        return ResponseEntity.ok(new SuccessApiResponse<>("Employee created successfully", response));
    }

    @DeleteMapping("/employees/{employeeId}")
    ResponseEntity<?> deleteEmployee(@PathVariable String employeeId, UserContext ctx) {
        userService.deleteEmployee(employeeId, ctx.getOrgId());
        return ResponseEntity.ok(new SuccessApiResponse<>("Employee deleted successfully"));
    }

    @PutMapping("/employees/{employeeId}")
    ResponseEntity<?> updateEmployee(@PathVariable String employeeId,
                                     @RequestBody @Valid UpdateEmployeeRequest request,
                                     UserContext ctx) {
        UserResponse response = userService.updateEmployee(employeeId, request, ctx.getOrgId());
        return ResponseEntity.ok(new SuccessApiResponse<>("Employee updated successfully", response));
    }

    @PostMapping("/employees/{employeeId}/resend-verification")
    ResponseEntity<?> resendVerification(@PathVariable String employeeId, UserContext ctx) {
        userService.resendVerificationForEmployee(employeeId, ctx.getOrgId());
        return ResponseEntity.ok(new SuccessApiResponse<>("Verification code resent successfully"));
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
