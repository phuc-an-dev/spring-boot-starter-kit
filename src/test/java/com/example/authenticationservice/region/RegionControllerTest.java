package com.example.authenticationservice.region;

import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.region.dto.RegionQueryRequest;
import com.example.authenticationservice.region.dto.RegionRequest;
import com.example.authenticationservice.region.dto.RegionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RegionController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("RegionController Tests")
class RegionControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private RegionService regionService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/v1/regions - Should create region")
    void create_ShouldReturnSuccess() throws Exception {
        RegionRequest request = new RegionRequest("Asia");
        RegionResponse response = RegionResponse.builder().id("1").name("Asia").build();
        given(regionService.create(any(RegionRequest.class))).willReturn(response);
        mockMvc.perform(
                        post("/api/v1/regions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Region created successfully"))
                .andExpect(jsonPath("$.data.name").value("Asia"));
    }

    @Test
    @DisplayName("GET /api/v1/regions - Should return page of regions")
    void getAll_ShouldReturnPage() throws Exception {
        RegionResponse response = RegionResponse.builder().id("1").name("Asia").build();
        PageResponse<RegionResponse> pageResponse =
                new PageResponse<>(new PageImpl<>(List.of(response)));
        given(regionService.getAll(any(RegionQueryRequest.class))).willReturn(pageResponse);
        mockMvc.perform(get("/api/v1/regions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.data[0].name").value("Asia"));
    }

    @Test
    @DisplayName("PUT /api/v1/regions/{id} - Should update region")
    void update_ShouldReturnSuccess() throws Exception {
        RegionRequest request = new RegionRequest("Europe");
        RegionResponse response = RegionResponse.builder().id("1").name("Europe").build();
        given(regionService.update(eq("1"), any(RegionRequest.class))).willReturn(response);
        mockMvc.perform(
                        put("/api/v1/regions/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Region updated successfully"))
                .andExpect(jsonPath("$.data.name").value("Europe"));
    }

    @Test
    @DisplayName("DELETE /api/v1/regions/{id} - Should delete region")
    void delete_ShouldReturnSuccess() throws Exception {
        mockMvc.perform(delete("/api/v1/regions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Region deleted successfully"));
    }
}
