package com.example.authenticationservice.auth;

import com.example.authenticationservice.auth.dto.LoginRequest;
import com.example.authenticationservice.auth.dto.LoginResponse;
import com.example.authenticationservice.global.enums.ErrorCode;
import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.global.exception.ApplicationException;
import com.example.authenticationservice.global.exception.ApplicationValidationException;
import com.example.authenticationservice.global.exception.EntityNotFoundException;
import com.example.authenticationservice.token.CookieService;
import com.example.authenticationservice.token.TokenRevocationService;
import com.example.authenticationservice.token.TokenService;
import com.example.authenticationservice.user.User;
import com.example.authenticationservice.user.UserMapper;
import com.example.authenticationservice.user.UserRepository;
import com.example.authenticationservice.user.dto.UserRequest;
import com.example.authenticationservice.user.dto.UserResponse;
import com.example.authenticationservice.verification.UserVerificationService;
import com.nimbusds.jwt.JWTClaimsSet;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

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
    TokenRevocationService tokenRevocationService;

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
        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () ->
                                        new ApplicationException(
                                                ErrorCode.AUTHENTICATION_PASSWORD_NOT_MATCHED));
        if (!user.getIsVerified()) {
            userVerificationService.sendVerifiedCode(user.getEmail());
            throw new ApplicationException(ErrorCode.AUTHENTICATION_ACCOUNT_NOT_VERIFIED);
        }
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new ApplicationException(ErrorCode.AUTHENTICATION_PASSWORD_NOT_MATCHED);
        }
        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);
        cookieService.addAuthenticationCookie(accessToken, refreshToken);
        return LoginResponse.builder().token(accessToken).authenticated(true).build();
    }

    @Transactional
    public void logout() {
        revokeTokenIfPresent(cookieService.getCookie(CookieService.ACCESS_TOKEN));
        revokeTokenIfPresent(cookieService.getCookie(CookieService.REFRESH_TOKEN));
        cookieService.removeAuthenticationCookie();
    }

    @Transactional
    public LoginResponse refreshToken() {
        String refreshToken = cookieService.getCookie(CookieService.REFRESH_TOKEN);
        if (refreshToken == null || !tokenService.introspect(refreshToken)) {
            throw new ApplicationException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
        JWTClaimsSet claims = tokenService.getClaims(refreshToken);
        if (claims == null) {
            throw new ApplicationException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
        String jti = claims.getJWTID();
        if (jti != null && tokenRevocationService.isRevoked(jti)) {
            throw new ApplicationException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
        String email = claims.getSubject();
        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "User not found with email: " + email));
        revokeTokenIfPresent(cookieService.getCookie(CookieService.ACCESS_TOKEN));
        revokeTokenIfPresent(refreshToken);
        String newAccessToken = tokenService.generateAccessToken(user);
        String newRefreshToken = tokenService.generateRefreshToken(user);
        cookieService.addAuthenticationCookie(newAccessToken, newRefreshToken);
        return LoginResponse.builder().token(newAccessToken).authenticated(true).build();
    }

    private void revokeTokenIfPresent(String token) {
        if (token == null) return;
        JWTClaimsSet claims = tokenService.getClaims(token);
        if (claims == null) return;
        String jti = claims.getJWTID();
        Date expiry = claims.getExpirationTime();
        if (jti != null && expiry != null) {
            tokenRevocationService.revoke(jti, expiry.toInstant());
        }
    }
}
