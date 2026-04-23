package com.example.authenticationservice.region;

import com.example.authenticationservice.region.dto.RegionRequest;
import com.example.authenticationservice.region.dto.RegionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RegionMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    Region toRegion(RegionRequest request);

    RegionResponse toRegionResponse(Region region);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    void updateRegion(@MappingTarget Region region, RegionRequest request);
}
