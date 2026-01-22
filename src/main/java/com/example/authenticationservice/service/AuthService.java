package com.example.authenticationservice.service;

import com.example.authenticationservice.constant.ApplicationResponseCode;
import com.example.authenticationservice.dto.request.LoginRequest;
import com.example.authenticationservice.dto.request.UserRequest;
import com.example.authenticationservice.dto.response.LoginResponse;
import com.example.authenticationservice.dto.response.UserResponse;
import com.example.authenticationservice.entity.User;
import com.example.authenticationservice.enums.Role;
import com.example.authenticationservice.exception.ApplicationException;
import com.example.authenticationservice.exception.ApplicationValidationException;
import com.example.authenticationservice.exception.EntityNotFoundException;
import com.example.authenticationservice.mapper.UserMapper;
import com.example.authenticationservice.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthService {
    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    UserVerificationService userVerificationService;
    TokenService tokenService;
    CookieService cookieService;

    public UserResponse register(UserRequest userRequest) {
        User user = userMapper.toUser(userRequest);
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setRole(Role.USER);
        user.setIsVerified(false);
        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            log.error("Error saving user: {}", e.getMessage());
            throw new ApplicationValidationException("Email already existed");
        }
        userVerificationService.sendVerifiedCode(user.getEmail());
        return userMapper.toUserResponse(user);
    }

    public LoginResponse login(LoginRequest loginRequest) {
        String email = loginRequest.getEmail();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("User not found with email: " + email));
        if (!user.getIsVerified()) {
            userVerificationService.sendVerifiedCode(user.getEmail());
            throw new ApplicationException("Account is not verified", ApplicationResponseCode.AUTHENTICATION_ACCOUNT_NOT_VERIFIED);
        }
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new ApplicationException("Password incorrect", ApplicationResponseCode.AUTHENTICATION_PASSWORD_NOT_MATCHED);
        }
        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);
        cookieService.addAuthenticationCookie(accessToken, refreshToken);
        return LoginResponse.builder().token(accessToken).authenticated(true).build();
    }
}
