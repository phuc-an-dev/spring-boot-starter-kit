package com.example.authenticationservice.region.dto;

import com.example.authenticationservice.subregion.dto.SubRegionResponse;
import java.time.Instant;
import java.util.List;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RegionResponse {
    String id;
    String name;
    List<SubRegionResponse> subRegionList;
    Instant createdAt;
    Instant updatedAt;
}
