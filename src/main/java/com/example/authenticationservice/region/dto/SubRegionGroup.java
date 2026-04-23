package com.example.authenticationservice.region.dto;

import com.example.authenticationservice.subregion.dto.SubRegionResponse;
import java.util.List;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor(staticName = "of")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubRegionGroup {
  List<SubRegionResponse> subRegionList;
}
