package com.example.authenticationservice.auth;

import com.example.authenticationservice.auth.dto.LoginRequest;
import com.example.authenticationservice.auth.dto.LoginResponse;
import com.example.authenticationservice.global.response.SuccessApiResponse;
import com.example.authenticationservice.user.dto.UserRequest;
import com.example.authenticationservice.user.dto.UserResponse;
import com.example.authenticationservice.verification.UserVerificationService;
import com.example.authenticationservice.verification.dto.ConfirmVerifiedCodeRequest;
import com.example.authenticationservice.verification.dto.ResendVerifyCodeRequest;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auths")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthController {
    AuthService authService;
    UserVerificationService userVerificationService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest authRequest) {
        LoginResponse authResponse = authService.login(authRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>(authResponse));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid UserRequest userRequest) {
        UserResponse userResponse = authService.register(userRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>(userResponse));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(
            @RequestBody @Valid ConfirmVerifiedCodeRequest confirmVerifiedCodeRequest) {
        userVerificationService.confirmVerifiedCode(confirmVerifiedCodeRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>());
    }

    @PostMapping("/resend-verify-code")
    public ResponseEntity<?> resendVerifyCode(@RequestBody @Valid ResendVerifyCodeRequest request) {
        userVerificationService.resendVerificationCode(request.getEmail());
        return ResponseEntity.ok(new SuccessApiResponse<>());
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        authService.logout();
        return ResponseEntity.ok(new SuccessApiResponse<>("Logged out successfully", null));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh() {
        LoginResponse response = authService.refreshToken();
        return ResponseEntity.ok(new SuccessApiResponse<>(response));
    }
}
