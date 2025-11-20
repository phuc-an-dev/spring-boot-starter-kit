package com.example.authenticationservice.service;

import com.example.authenticationservice.constant.ApplicationResponseCode;
import com.example.authenticationservice.entity.Permission;
import com.example.authenticationservice.entity.Role;
import com.example.authenticationservice.entity.User;
import com.example.authenticationservice.exception.ApplicationException;
import com.example.authenticationservice.properties.AppProperties;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TokenService {
    AppProperties appProperties;

    public String generateAccessToken(User user) {
        return generateToken(user, appProperties.getAccessTokenExpiresIn());
    }

    public String generateRefreshToken(User user) {
        return generateToken(user, appProperties.getRefreshTokenExpiresIn());
    }

    public String generateToken(User user, long expiryInSeconds) {
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getEmail())
                .issuer("authentication-service")
                .issueTime(new Date())
                .expirationTime(new Date(Instant.now().plus(expiryInSeconds, ChronoUnit.SECONDS).toEpochMilli()))
                .claim("email", user.getEmail())
                .claim("organizationId", user.getOrganizationId())
                .claim("scope", buildScope(user))
                .build();
        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), jwtClaimsSet);
        try {
            signedJWT.sign(new MACSigner(appProperties.getJwtSecretKey().getBytes()));
        } catch (JOSEException e) {
            log.error("Error signing JWT: {}", e.getMessage(), e);
            throw new ApplicationException("Error generating token", ApplicationResponseCode.GENERATE_TOKEN_ERROR);
        }
        return signedJWT.serialize();
    }

    public String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        if (CollectionUtils.isEmpty(user.getRoles())) {
            return "";
        }
        for (Role role : user.getRoles()) {
            stringJoiner.add(role.getName());
            if (CollectionUtils.isEmpty(role.getPermissions())) {
                continue;
            }
            for (Permission permission : role.getPermissions()) {
                stringJoiner.add(permission.getName());
            }
        }
        return stringJoiner.toString();
    }

    public boolean introspect(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            Date expirationTime = jwt.getJWTClaimsSet().getExpirationTime();
            if (expirationTime == null) {
                return false;
            }
            if (expirationTime.before(new Date())) {
                log.warn("JWT introspection failed: token is expired at {}", expirationTime);
                return false;
            }
            JWSVerifier verifier = new MACVerifier(appProperties.getJwtSecretKey().getBytes());
            return jwt.verify(verifier);
        } catch (ParseException e) {
            log.error("JWT introspection failed: unable to parse token. Error: {}", e.getMessage(), e);
            return false;
        } catch (JOSEException e) {
            log.error("JWT introspection failed: signature verification process failed. Error: {}", e.getMessage(), e);
            return false;
        }
    }

}
