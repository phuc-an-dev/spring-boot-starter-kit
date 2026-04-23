package com.example.authenticationservice.region;

import com.example.authenticationservice.global.exception.EntityNotFoundException;
import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.region.dto.RegionQueryRequest;
import com.example.authenticationservice.region.dto.RegionQueryRequest.Include;
import com.example.authenticationservice.region.dto.RegionRequest;
import com.example.authenticationservice.region.dto.RegionResponse;
import com.example.authenticationservice.region.dto.SubRegionGroup;
import com.example.authenticationservice.subregion.SubRegion;
import com.example.authenticationservice.subregion.SubRegionMapper;
import com.example.authenticationservice.subregion.SubRegionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RegionService {
    RegionRepository regionRepository;
    RegionMapper regionMapper;
    SubRegionRepository subRegionRepository;
    SubRegionMapper subRegionMapper;

    @Transactional
    @PreAuthorize("hasAuthority('region:create')")
    public RegionResponse create(RegionRequest request) {
        Region region = regionRepository.save(regionMapper.toRegion(request));
        return regionMapper.toRegionResponse(region);
    }

    @PreAuthorize("hasAuthority('region:read')")
    public RegionResponse getById(String id, Set<Include> includeSet) {
        Region region =
                regionRepository
                        .findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Region not found"));
        RegionResponse response = regionMapper.toRegionResponse(region);
        if (includeSet != null && includeSet.contains(Include.SUB_REGIONS)) {
            populateSubRegions(List.of(response));
        }
        return response;
    }

    @PreAuthorize("hasAuthority('region:filter')")
    public PageResponse<RegionResponse> getAll(RegionQueryRequest request) {
        Page<Region> regionPage = regionRepository.findAll(request.build(), request.getPageable());
        Page<RegionResponse> responsePage = regionPage.map(regionMapper::toRegionResponse);
        if (request.getIncludes() != null && request.getIncludes().contains(Include.SUB_REGIONS)) {
            populateSubRegions(responsePage.getContent());
        }
        return new PageResponse<>(responsePage);
    }

    private void populateSubRegions(List<RegionResponse> regionResponseList) {
        List<String> regionIdList = regionResponseList.stream().map(RegionResponse::getId).toList();
        List<SubRegion> subRegionList = subRegionRepository.findByRegionIdIn(regionIdList);
        Map<String, SubRegionGroup> subRegionGroupMap =
                subRegionList.stream()
                        .map(subRegionMapper::toResponse)
                        .collect(
                                Collectors.groupingBy(
                                        sr -> sr.getRegion().getId(),
                                        Collectors.collectingAndThen(
                                                Collectors.toList(), SubRegionGroup::of)));
        for (RegionResponse regionResponse : regionResponseList) {
            SubRegionGroup group = subRegionGroupMap.get(regionResponse.getId());
            regionResponse.setSubRegionList(group != null ? group.getSubRegionList() : List.of());
        }
    }

    @Transactional
    @PreAuthorize("hasAuthority('region:update')")
    public RegionResponse update(String id, RegionRequest request) {
        Region region =
                regionRepository
                        .findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Region not found"));
        regionMapper.updateRegion(region, request);
        region = regionRepository.save(region);
        return regionMapper.toRegionResponse(region);
    }

    @Transactional
    @PreAuthorize("hasAuthority('region:delete')")
    public void delete(String id) {
        Region region =
                regionRepository
                        .findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Region not found"));
        region.setIsDeleted(true);
        regionRepository.save(region);
    }
}
