package com.example.authenticationservice.global.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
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
