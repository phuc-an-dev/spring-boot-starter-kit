package com.example.authenticationservice.subregion;

import com.example.authenticationservice.subregion.dto.SubRegionRequest;
import com.example.authenticationservice.subregion.dto.SubRegionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SubRegionMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "region", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    SubRegion toEntity(SubRegionRequest request);

    SubRegionResponse toResponse(SubRegion subRegion);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "region", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    void updateEntity(@MappingTarget SubRegion subRegion, SubRegionRequest request);
}
