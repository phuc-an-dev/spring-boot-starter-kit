package com.example.authenticationservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoginByGoogleIdTokenRequest {
    @NotBlank(message = "Missing Google Id Token")
    String googleIdToken;
}
