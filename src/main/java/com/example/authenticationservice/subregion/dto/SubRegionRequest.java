package com.example.authenticationservice.subregion.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubRegionRequest {
    @NotBlank(message = "Sub-region name is required")
    String name;

    @NotBlank(message = "Region ID is required")
    String regionId;
}
