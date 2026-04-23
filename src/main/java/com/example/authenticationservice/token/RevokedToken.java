package com.example.authenticationservice.token;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "revoked_tokens")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RevokedToken {
    @Id String jti;

    @Column(nullable = false)
    Instant revokedAt;

    @Column(nullable = false)
    Instant expiresAt;
}
