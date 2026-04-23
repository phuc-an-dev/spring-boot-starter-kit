package com.example.authenticationservice.region;

import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.global.response.SuccessApiResponse;
import com.example.authenticationservice.region.dto.RegionQueryRequest;
import com.example.authenticationservice.region.dto.RegionQueryRequest.Include;
import com.example.authenticationservice.region.dto.RegionRequest;
import com.example.authenticationservice.region.dto.RegionResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/regions")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RegionController {
    RegionService regionService;

    @PostMapping
    ResponseEntity<?> create(@RequestBody @Valid RegionRequest request) {
        RegionResponse response = regionService.create(request);
        return ResponseEntity.ok(new SuccessApiResponse<>("Region created successfully", response));
    }

    @GetMapping("/{id}")
    ResponseEntity<?> getById(
            @PathVariable String id, @RequestParam(required = false) Set<Include> includeSet) {
        RegionResponse response = regionService.getById(id, includeSet);
        return ResponseEntity.ok(new SuccessApiResponse<>(response));
    }

    @GetMapping
    ResponseEntity<?> getAll(RegionQueryRequest request) {
        PageResponse<RegionResponse> response = regionService.getAll(request);
        return ResponseEntity.ok(new SuccessApiResponse<>(response));
    }

    @PutMapping("/{id}")
    ResponseEntity<?> update(@PathVariable String id, @RequestBody @Valid RegionRequest request) {
        RegionResponse response = regionService.update(id, request);
        return ResponseEntity.ok(new SuccessApiResponse<>("Region updated successfully", response));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<?> delete(@PathVariable String id) {
        regionService.delete(id);
        return ResponseEntity.ok(new SuccessApiResponse<>("Region deleted successfully"));
    }
}
