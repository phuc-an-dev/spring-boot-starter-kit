package com.example.authenticationservice.global.properties;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AppProperties {
    String jwtSecretKey;
    int accessTokenExpiresIn;
    int refreshTokenExpiresIn;
    int cookieExpiresIn;
    String cookieDomain;
    String[] allowedOrigins;
    String clientUrl;
    String adminEmail;
}
