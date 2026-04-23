package com.example.authenticationservice.global.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
@ConfigurationProperties(prefix = "app.s3")
@Validated
public class S3Properties {
    @NotBlank
    String bucketName;
    @NotBlank
    String envPrefix;     // local | dev | prod
    String publicBaseUrl;            // optional – only needed for public-ACL files
    @Min(1)
    int presignedUrlExpiryMinutes;
}
