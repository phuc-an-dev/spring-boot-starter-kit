package com.example.authenticationservice.dto.request;

import com.example.authenticationservice.constant.ApplicationRegex;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email")
    String email;
    @NotBlank(message = "Password is required")
    @Pattern(regexp = ApplicationRegex.passwordRegex, message = "Password must contain 8 to 32 characters, including uppercase, lowercase, number, and special character (.?!@&)")
    String password;
}
