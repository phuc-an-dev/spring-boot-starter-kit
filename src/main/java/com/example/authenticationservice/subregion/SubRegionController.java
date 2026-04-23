package com.example.authenticationservice.subregion;

import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.global.response.SuccessApiResponse;
import com.example.authenticationservice.subregion.dto.SubRegionQueryRequest;
import com.example.authenticationservice.subregion.dto.SubRegionRequest;
import com.example.authenticationservice.subregion.dto.SubRegionResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sub-regions")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubRegionController {
    SubRegionService subRegionService;

    @PostMapping
    @PreAuthorize("hasAuthority('sub_region:create')")
    ResponseEntity<?> create(@RequestBody @Valid SubRegionRequest request) {
        SubRegionResponse response = subRegionService.create(request);
        return ResponseEntity.ok(
                new SuccessApiResponse<>("Sub-region created successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sub_region:read')")
    ResponseEntity<?> getById(@PathVariable String id) {
        SubRegionResponse response = subRegionService.getById(id);
        return ResponseEntity.ok(new SuccessApiResponse<>(response));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('sub_region:filter')")
    ResponseEntity<?> getAll(SubRegionQueryRequest request) {
        PageResponse<SubRegionResponse> response = subRegionService.getAll(request);
        return ResponseEntity.ok(new SuccessApiResponse<>(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('sub_region:update')")
    ResponseEntity<?> update(
            @PathVariable String id, @RequestBody @Valid SubRegionRequest request) {
        SubRegionResponse response = subRegionService.update(id, request);
        return ResponseEntity.ok(
                new SuccessApiResponse<>("Sub-region updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sub_region:delete')")
    ResponseEntity<?> delete(@PathVariable String id) {
        subRegionService.delete(id);
        return ResponseEntity.ok(new SuccessApiResponse<>("Sub-region deleted successfully"));
    }
}
