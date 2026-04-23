package com.example.authenticationservice.region;

import com.example.authenticationservice.global.exception.EntityNotFoundException;
import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.region.dto.RegionQueryRequest;
import com.example.authenticationservice.region.dto.RegionRequest;
import com.example.authenticationservice.region.dto.RegionResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegionService Tests")
class RegionServiceTest {
    @Mock
    private RegionRepository regionRepository;
    @Mock
    private RegionMapper regionMapper;
    @InjectMocks
    private RegionService regionService;

    @Nested
    @DisplayName("create() Tests")
    class CreateTests {
        @Test
        @DisplayName("Should create region successfully")
        void givenValidRequest_whenCreate_thenReturnResponse() {
            RegionRequest request = new RegionRequest("Asia");
            Region region = Region.builder().name("Asia").build();
            Region savedRegion = Region.builder().id("1").name("Asia").build();
            RegionResponse response = RegionResponse.builder().id("1").name("Asia").build();
            given(regionMapper.toRegion(request)).willReturn(region);
            given(regionRepository.save(region)).willReturn(savedRegion);
            given(regionMapper.toRegionResponse(savedRegion)).willReturn(response);
            RegionResponse result = regionService.create(request);
            assertThat(result).isEqualTo(response);
        }
    }

    @Nested
    @DisplayName("getById() Tests")
    class GetByIdTests {
        @Test
        @DisplayName("Should return region when exists")
        void givenExistingId_whenGetById_thenReturnResponse() {
            Region region = Region.builder().id("1").name("Asia").build();
            RegionResponse response = RegionResponse.builder().id("1").name("Asia").build();
            given(regionRepository.findById("1")).willReturn(Optional.of(region));
            given(regionMapper.toRegionResponse(region)).willReturn(response);
            RegionResponse result = regionService.getById("1");
            assertThat(result).isEqualTo(response);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when not exists")
        void givenNonExistentId_whenGetById_thenThrowException() {
            given(regionRepository.findById("1")).willReturn(Optional.empty());
            assertThatThrownBy(() -> regionService.getById("1"))
                    .isInstanceOf(EntityNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("delete() Tests")
    class DeleteTests {
        @Test
        @DisplayName("Should soft delete region")
        void givenExistingId_whenDelete_thenSetIsDeletedTrue() {
            Region region = Region.builder().id("1").name("Asia").isDeleted(false).build();
            given(regionRepository.findById("1")).willReturn(Optional.of(region));
            regionService.delete("1");
            assertThat(region.getIsDeleted()).isTrue();
            then(regionRepository).should().save(region);
        }
    }

    @Nested
    @DisplayName("getAll() Tests")
    class GetAllTests {
        @Test
        @DisplayName("Should return page of regions")
        void givenRequest_whenGetAll_thenReturnPageResponse() {
            RegionQueryRequest request = new RegionQueryRequest();
            Region region = Region.builder().id("1").name("Asia").build();
            RegionResponse response = RegionResponse.builder().id("1").name("Asia").build();
            Page<Region> page = new PageImpl<>(List.of(region));
            given(regionRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .willReturn(page);
            given(regionMapper.toRegionResponse(region)).willReturn(response);
            PageResponse<RegionResponse> result = regionService.getAll(request);
            assertThat(result.getData()).hasSize(1);
            assertThat(result.getData().get(0)).isEqualTo(response);
        }
    }
}
