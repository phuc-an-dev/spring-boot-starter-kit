package com.example.authenticationservice.service;

import com.example.authenticationservice.constant.ApplicationResponseCode;
import com.example.authenticationservice.constant.RoleConstants;
import com.example.authenticationservice.dto.request.LoginRequest;
import com.example.authenticationservice.dto.request.UserRequest;
import com.example.authenticationservice.dto.response.LoginResponse;
import com.example.authenticationservice.dto.response.UserResponse;
import com.example.authenticationservice.entity.Role;
import com.example.authenticationservice.entity.User;
import com.example.authenticationservice.exception.ApplicationException;
import com.example.authenticationservice.exception.ApplicationValidationException;
import com.example.authenticationservice.exception.EntityNotFoundException;
import com.example.authenticationservice.mapper.UserMapper;
import com.example.authenticationservice.repository.RoleRepository;
import com.example.authenticationservice.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthService {
    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    UserVerificationService userVerificationService;
    RoleRepository roleRepository;
    TokenService tokenService;
    CookieService cookieService;

    public UserResponse register(UserRequest userRequest) {
        User user = userMapper.toUser(userRequest);
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        // Get manager role
        Role role = roleRepository.findById(RoleConstants.ROLE_USER).orElseThrow(() -> new EntityNotFoundException("Role user not found"));
        user.setRoles(Set.of(role));
        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            log.error("Error saving user: {}", e.getMessage());
            throw new ApplicationValidationException("Email already existed");
        }
        userVerificationService.sendVerifiedCode(user.getEmail());
        return userMapper.toUserResponse(user);
    }

    public LoginResponse login(LoginRequest authRequest) {
        String email = authRequest.getEmail();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("User not found with id: " + email));
        boolean isVerified = user.getIsVerified();
        if (!isVerified) {
            userVerificationService.sendVerifiedCode(user.getEmail());
            throw new ApplicationException("Account is not verified", ApplicationResponseCode.AUTHENTICATION_ACCOUNT_NOT_VERIFIED);
        }
        if (!passwordEncoder.matches(authRequest.getPassword(), user.getPassword())) {
            throw new ApplicationException("Password incorrect", ApplicationResponseCode.AUTHENTICATION_PASSWORD_INCORRECT);
        }
        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);
        cookieService.addAuthenticationCookie(user.getId(), accessToken, refreshToken);
        return LoginResponse.builder().token(accessToken).authenticated(true).build();
    }
}
