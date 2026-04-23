package com.example.authenticationservice.global.config;

import com.example.authenticationservice.global.properties.AppProperties;
import com.example.authenticationservice.token.TokenRevocationService;
import com.example.authenticationservice.token.TokenService;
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
    final TokenRevocationService tokenRevocationService;
    NimbusJwtDecoder jwtDecoder;

    @PostConstruct
    public void init() {
        byte[] key = appProperties.getJwtSecretKey().getBytes();
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, "RAW");
        this.jwtDecoder =
                NimbusJwtDecoder.withSecretKey(secretKeySpec)
                        .macAlgorithm(MacAlgorithm.HS256)
                        .build();
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        if (!tokenService.introspect(token)) {
            throw new JwtException("Invalid token");
        }
        Jwt jwt = jwtDecoder.decode(token);
        String jti = jwt.getId();
        if (jti != null && tokenRevocationService.isRevoked(jti)) {
            throw new JwtException("Token has been revoked");
        }
        return jwt;
    }
}
