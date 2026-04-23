package com.example.authenticationservice.subregion.dto;

import com.example.authenticationservice.region.dto.RegionResponse;
import java.time.Instant;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubRegionResponse {
    String id;
    String name;
    RegionResponse region;
    Instant createdAt;
    Instant updatedAt;
}
