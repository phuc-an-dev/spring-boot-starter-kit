package com.example.authenticationservice.region.dto;

import com.example.authenticationservice.subregion.dto.SubRegionResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor(staticName = "of")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubRegionGroup {
    List<SubRegionResponse> subRegionList;
}
