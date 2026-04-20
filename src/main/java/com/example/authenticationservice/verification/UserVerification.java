package com.example.authenticationservice.verification;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserVerification {
    @Id
    String email;
    String verifiedCode;
    Instant verificationExpiresAt;
    Instant verificationSentAt;
}
