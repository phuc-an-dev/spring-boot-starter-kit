package com.example.authenticationservice.configuration;

import com.example.authenticationservice.properties.AppProperties;
import com.example.authenticationservice.service.TokenService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CustomJwtDecoder implements JwtDecoder {
    final AppProperties appProperties;
    final TokenService tokenService;
    NimbusJwtDecoder jwtDecoder;

    @PostConstruct
    public void init() {
        byte[] key = appProperties.getJwtSecretKey().getBytes();
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, "RAW");
        this.jwtDecoder = NimbusJwtDecoder
                .withSecretKey(secretKeySpec)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        if (!tokenService.introspect(token)) {
            throw new JwtException("Invalid token");
        }
        return jwtDecoder.decode(token);
    }
}
