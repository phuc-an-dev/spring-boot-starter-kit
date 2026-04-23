package com.example.authenticationservice.subregion;

import com.example.authenticationservice.global.exception.EntityNotFoundException;
import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.region.Region;
import com.example.authenticationservice.region.RegionRepository;
import com.example.authenticationservice.subregion.dto.SubRegionQueryRequest;
import com.example.authenticationservice.subregion.dto.SubRegionRequest;
import com.example.authenticationservice.subregion.dto.SubRegionResponse;
import com.example.authenticationservice.testdata.entity.SubRegionTestBuilder;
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
@DisplayName("SubRegionService Tests")
class SubRegionServiceTest {
    @Mock
    private SubRegionRepository subRegionRepository;
    @Mock
    private RegionRepository regionRepository;
    @Mock
    private SubRegionMapper subRegionMapper;
    @InjectMocks
    private SubRegionService subRegionService;

    @Nested
    @DisplayName("create() Tests")
    class CreateTests {
        @Test
        @DisplayName("Should create sub-region successfully")
        void givenValidRequest_whenCreate_thenReturnResponse() {
            SubRegionRequest request = new SubRegionRequest("Southeast Asia", "region-1");
            Region region = Region.builder().id("region-1").name("Asia").build();
            SubRegion subRegion = SubRegion.builder().name("Southeast Asia").build();
            SubRegion savedSubRegion =
                    SubRegion.builder().id("1").name("Southeast Asia").region(region).build();
            SubRegionResponse response =
                    SubRegionResponse.builder().id("1").name("Southeast Asia").build();
            given(regionRepository.findById("region-1")).willReturn(Optional.of(region));
            given(subRegionMapper.toEntity(request)).willReturn(subRegion);
            given(subRegionRepository.save(subRegion)).willReturn(savedSubRegion);
            given(subRegionMapper.toResponse(savedSubRegion)).willReturn(response);
            SubRegionResponse result = subRegionService.create(request);
            assertThat(result).isEqualTo(response);
            assertThat(subRegion.getRegion()).isEqualTo(region);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when region not exists")
        void givenNonExistentRegionId_whenCreate_thenThrowException() {
            SubRegionRequest request = new SubRegionRequest("Southeast Asia", "invalid");
            given(regionRepository.findById("invalid")).willReturn(Optional.empty());
            assertThatThrownBy(() -> subRegionService.create(request))
                    .isInstanceOf(EntityNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getById() Tests")
    class GetByIdTests {
        @Test
        @DisplayName("Should return sub-region when exists")
        void givenExistingId_whenGetById_thenReturnResponse() {
            SubRegion subRegion = SubRegionTestBuilder.builder().id("1").build();
            SubRegionResponse response =
                    SubRegionResponse.builder().id("1").name("Test SubRegion").build();
            given(subRegionRepository.findById("1")).willReturn(Optional.of(subRegion));
            given(subRegionMapper.toResponse(subRegion)).willReturn(response);
            SubRegionResponse result = subRegionService.getById("1");
            assertThat(result).isEqualTo(response);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when not exists")
        void givenNonExistentId_whenGetById_thenThrowException() {
            given(subRegionRepository.findById("1")).willReturn(Optional.empty());
            assertThatThrownBy(() -> subRegionService.getById("1"))
                    .isInstanceOf(EntityNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("update() Tests")
    class UpdateTests {
        @Test
        @DisplayName("Should update sub-region successfully")
        void givenValidRequest_whenUpdate_thenReturnResponse() {
            SubRegionRequest request = new SubRegionRequest("New Name", "region-2");
            Region newRegion = Region.builder().id("region-2").name("Europe").build();
            SubRegion subRegion = SubRegionTestBuilder.builder().id("1").build();
            SubRegionResponse response =
                    SubRegionResponse.builder().id("1").name("New Name").build();
            given(subRegionRepository.findById("1")).willReturn(Optional.of(subRegion));
            given(regionRepository.findById("region-2")).willReturn(Optional.of(newRegion));
            given(subRegionRepository.save(subRegion)).willReturn(subRegion);
            given(subRegionMapper.toResponse(subRegion)).willReturn(response);
            SubRegionResponse result = subRegionService.update("1", request);
            assertThat(result).isEqualTo(response);
            then(subRegionMapper).should().updateEntity(subRegion, request);
            assertThat(subRegion.getRegion()).isEqualTo(newRegion);
        }
    }

    @Nested
    @DisplayName("delete() Tests")
    class DeleteTests {
        @Test
        @DisplayName("Should soft delete sub-region")
        void givenExistingId_whenDelete_thenSetIsDeletedTrue() {
            SubRegion subRegion = SubRegionTestBuilder.builder().id("1").isDeleted(false).build();
            given(subRegionRepository.findById("1")).willReturn(Optional.of(subRegion));
            subRegionService.delete("1");
            assertThat(subRegion.getIsDeleted()).isTrue();
            then(subRegionRepository).should().save(subRegion);
        }
    }

    @Nested
    @DisplayName("getAll() Tests")
    class GetAllTests {
        @Test
        @DisplayName("Should return page of sub-regions")
        void givenRequest_whenGetAll_thenReturnPageResponse() {
            SubRegionQueryRequest request = new SubRegionQueryRequest();
            SubRegion subRegion = SubRegionTestBuilder.builder().id("1").build();
            SubRegionResponse response = SubRegionResponse.builder().id("1").build();
            Page<SubRegion> page = new PageImpl<>(List.of(subRegion));
            given(subRegionRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .willReturn(page);
            given(subRegionMapper.toResponse(subRegion)).willReturn(response);
            PageResponse<SubRegionResponse> result = subRegionService.getAll(request);
            assertThat(result.getData()).hasSize(1);
            assertThat(result.getData().get(0)).isEqualTo(response);
        }
    }
}
