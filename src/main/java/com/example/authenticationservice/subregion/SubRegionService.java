package com.example.authenticationservice.subregion;

import com.example.authenticationservice.global.exception.EntityNotFoundException;
import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.region.Region;
import com.example.authenticationservice.region.RegionRepository;
import com.example.authenticationservice.subregion.dto.SubRegionQueryRequest;
import com.example.authenticationservice.subregion.dto.SubRegionRequest;
import com.example.authenticationservice.subregion.dto.SubRegionResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubRegionService {
    SubRegionRepository subRegionRepository;
    RegionRepository regionRepository;
    SubRegionMapper subRegionMapper;

    @Transactional
    public SubRegionResponse create(SubRegionRequest request) {
        Region region =
                regionRepository
                        .findById(request.getRegionId())
                        .orElseThrow(() -> new EntityNotFoundException("Region not found"));
        SubRegion subRegion = subRegionMapper.toEntity(request);
        subRegion.setRegion(region);
        return subRegionMapper.toResponse(subRegionRepository.save(subRegion));
    }

    public SubRegionResponse getById(String id) {
        SubRegion subRegion =
                subRegionRepository
                        .findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Sub-region not found"));
        return subRegionMapper.toResponse(subRegion);
    }

    @Transactional
    public SubRegionResponse update(String id, SubRegionRequest request) {
        SubRegion subRegion =
                subRegionRepository
                        .findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Sub-region not found"));
        Region region =
                regionRepository
                        .findById(request.getRegionId())
                        .orElseThrow(() -> new EntityNotFoundException("Region not found"));
        subRegionMapper.updateEntity(subRegion, request);
        subRegion.setRegion(region);
        return subRegionMapper.toResponse(subRegionRepository.save(subRegion));
    }

    @Transactional
    public void delete(String id) {
        SubRegion subRegion =
                subRegionRepository
                        .findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Sub-region not found"));
        subRegion.setIsDeleted(true);
        subRegionRepository.save(subRegion);
    }

    public PageResponse<SubRegionResponse> getAll(SubRegionQueryRequest request) {
        Page<SubRegionResponse> page =
                subRegionRepository
                        .findAll(request.build(), request.getPageable())
                        .map(subRegionMapper::toResponse);
        return new PageResponse<>(page);
    }
}
