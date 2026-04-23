package com.example.authenticationservice.token;

import com.example.authenticationservice.global.enums.ErrorCode;
import com.example.authenticationservice.global.exception.ApplicationException;
import com.example.authenticationservice.global.properties.AppProperties;
import com.example.authenticationservice.user.User;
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

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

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
        Instant now = Instant.now();
        JWTClaimsSet jwtClaimsSet =
                new JWTClaimsSet.Builder()
                        .jwtID(UUID.randomUUID().toString())
                        .subject(user.getEmail())
                        .issuer("authentication-service")
                        .issueTime(Date.from(now))
                        .expirationTime(Date.from(now.plus(expiryInSeconds, ChronoUnit.SECONDS)))
                        .claim("email", user.getEmail())
                        .claim("organizationId", user.getOrganizationId())
                        .claim("scope", buildScope(user))
                        .build();
        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), jwtClaimsSet);
        try {
            signedJWT.sign(new MACSigner(appProperties.getJwtSecretKey().getBytes()));
        } catch (JOSEException e) {
            log.error("Error signing JWT: {}", e.getMessage(), e);
            throw new ApplicationException(ErrorCode.GENERATE_TOKEN_ERROR);
        }
        return signedJWT.serialize();
    }

    public String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        if (user.getRole() == null) {
            return "";
        }
        stringJoiner.add("ROLE_" + user.getRole());
        user.getRole()
                .getPermissions()
                .forEach(permission -> stringJoiner.add(permission.getPermission()));
        return stringJoiner.toString();
    }

    public JWTClaimsSet getClaims(String token) {
        try {
            return SignedJWT.parse(token).getJWTClaimsSet();
        } catch (ParseException e) {
            log.error("Failed to parse token claims: {}", e.getMessage());
            return null;
        }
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
            log.error(
                    "JWT introspection failed: unable to parse token. Error: {}",
                    e.getMessage(),
                    e);
            return false;
        } catch (JOSEException e) {
            log.error(
                    "JWT introspection failed: signature verification process failed. Error: {}",
                    e.getMessage(),
                    e);
            return false;
        }
    }
}
