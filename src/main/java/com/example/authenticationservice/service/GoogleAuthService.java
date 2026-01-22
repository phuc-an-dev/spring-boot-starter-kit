package com.example.authenticationservice.service;

import com.example.authenticationservice.dto.request.LoginByGoogleIdTokenRequest;
import com.example.authenticationservice.dto.response.LoginResponse;
import com.example.authenticationservice.entity.User;
import com.example.authenticationservice.exception.AuthenticationException;
import com.example.authenticationservice.repository.UserRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class GoogleAuthService {
    UserRepository userRepository;
    TokenService tokenService;
    GoogleIdTokenVerifier googleIdTokenVerifier;
    CookieService cookieService;

    public LoginResponse loginByGoogleIdToken(LoginByGoogleIdTokenRequest loginByGoogleIdTokenRequest) {
        Payload payload = verifyGoogleToken(loginByGoogleIdTokenRequest.getGoogleIdToken());
        String email = payload.getEmail();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            user = User.builder().email(email).build();
            userRepository.save(user);
        }
        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);
        cookieService.addAuthenticationCookie(accessToken, refreshToken);
        return LoginResponse.builder().token(accessToken).authenticated(true).build();
    }

    private Payload verifyGoogleToken(String googleIdToken) {
        try {
            GoogleIdToken token = googleIdTokenVerifier.verify(googleIdToken);
            if (token == null) {
                throw new AuthenticationException("Invalid Google ID token");
            }
            return token.getPayload();
        } catch (GeneralSecurityException e) {
            log.error("Security error verifying Google token: {}", e.getMessage(), e);
            throw new AuthenticationException("Token verification failed due to security error");
        } catch (IOException e) {
            log.error("IO error verifying Google token: {}", e.getMessage(), e);
            throw new AuthenticationException("Token verification failed due to IO error");
        }
    }
}
