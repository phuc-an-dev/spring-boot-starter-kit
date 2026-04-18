package com.example.authenticationservice.token;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TokenRevocationService {
    RevokedTokenRepository revokedTokenRepository;

    @Transactional
    public void revoke(String jti, Instant expiresAt) {
        if (revokedTokenRepository.existsById(jti)) return;
        revokedTokenRepository.save(
                RevokedToken.builder()
                        .jti(jti)
                        .revokedAt(Instant.now())
                        .expiresAt(expiresAt)
                        .build()
        );
    }

    public boolean isRevoked(String jti) {
        return revokedTokenRepository.existsByJtiAndExpiresAtAfter(jti, Instant.now());
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cleanupExpired() {
        log.info("Cleaning up expired revoked tokens");
        revokedTokenRepository.deleteExpired(Instant.now());
    }
}
