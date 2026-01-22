package com.example.authenticationservice.controller;

import com.example.authenticationservice.dto.request.ConfirmVerifiedCodeRequest;
import com.example.authenticationservice.dto.request.LoginByGoogleIdTokenRequest;
import com.example.authenticationservice.dto.request.LoginRequest;
import com.example.authenticationservice.dto.request.UserRequest;
import com.example.authenticationservice.dto.response.LoginResponse;
import com.example.authenticationservice.dto.response.SuccessApiResponse;
import com.example.authenticationservice.dto.response.UserResponse;
import com.example.authenticationservice.service.AuthService;
import com.example.authenticationservice.service.GoogleAuthService;
import com.example.authenticationservice.service.UserVerificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auths")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthController {
    AuthService authService;
    UserVerificationService userVerificationService;
    GoogleAuthService googleAuthService;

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

    @PostMapping("/google")
    public ResponseEntity<?> loginByGoogleIdToken(@Valid @RequestBody LoginByGoogleIdTokenRequest loginByGoogleIdTokenRequest) {
        LoginResponse authResponse = googleAuthService.loginByGoogleIdToken(loginByGoogleIdTokenRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>(authResponse));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestBody @Valid ConfirmVerifiedCodeRequest confirmVerifiedCodeRequest) {
        userVerificationService.confirmVerifiedCode(confirmVerifiedCodeRequest);
        return ResponseEntity.ok(new SuccessApiResponse<>());
    }

    @PostMapping("/resend-verify-code")
    public ResponseEntity<?> resendVerifyCode(@RequestBody @NotBlank(message = "Email must not be blank") String email) {
        userVerificationService.resendVerificationCode(email);
        return ResponseEntity.ok(new SuccessApiResponse<>());
    }
}
