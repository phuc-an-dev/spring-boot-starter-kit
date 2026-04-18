package com.example.authenticationservice.verification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfirmVerifiedCodeRequest {
    @NotBlank(message = "Verification code must not be blank")
    @Pattern(regexp = "^[0-9]{6}$", message = "Verification code must be a 6-digit number")
    String code;
    @NotBlank(message = "Email must not be blank")
    @Email(message = "Email must be a valid format")
    String email;
}
