package com.example.authenticationservice.user.dto;

import com.example.authenticationservice.global.constant.ApplicationRegex;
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
public class UserRequest {
  @NotBlank(message = "Email is required")
  @Email(message = "Invalid email")
  String email;

  @NotBlank(message = "Password is required")
  @Pattern(
      regexp = ApplicationRegex.passwordRegex,
      message =
          "Password must contain 8 to 32 characters, including uppercase, lowercase, number, and special character (.?!@&)")
  String password;
}
