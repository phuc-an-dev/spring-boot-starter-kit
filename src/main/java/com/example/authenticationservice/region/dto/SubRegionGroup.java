package com.example.authenticationservice.region.dto;

import com.example.authenticationservice.subregion.dto.SubRegionResponse;
import java.util.List;

public record SubRegionGroup(List<SubRegionResponse> subRegionList) {
    public static SubRegionGroup of(List<SubRegionResponse> subRegionList) {
        return new SubRegionGroup(subRegionList != null ? subRegionList : List.of());
    }
}
