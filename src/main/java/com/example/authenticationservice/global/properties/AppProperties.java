package com.example.authenticationservice.global.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Component
@ConfigurationProperties(prefix = "app")
@Validated
public class AppProperties {
    @NotBlank
    String jwtSecretKey;

    int accessTokenExpiresIn;

    int refreshTokenExpiresIn;

    int cookieExpiresIn;

    @NotBlank
    String cookieDomain;

    @NotEmpty
    String[] allowedOrigins;

    @NotBlank
    String clientUrl;

    String adminEmail;
}
