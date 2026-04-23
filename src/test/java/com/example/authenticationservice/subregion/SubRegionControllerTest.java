package com.example.authenticationservice.subregion;

import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.subregion.dto.SubRegionQueryRequest;
import com.example.authenticationservice.subregion.dto.SubRegionRequest;
import com.example.authenticationservice.subregion.dto.SubRegionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SubRegionController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("SubRegionController Tests")
class SubRegionControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private SubRegionService subRegionService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/v1/sub-regions - Should create sub-region")
    void create_ShouldReturnSuccess() throws Exception {
        SubRegionRequest request = new SubRegionRequest("Southeast Asia", "region-1");
        SubRegionResponse response =
                SubRegionResponse.builder().id("1").name("Southeast Asia").build();
        given(subRegionService.create(any(SubRegionRequest.class))).willReturn(response);
        mockMvc.perform(
                        post("/api/v1/sub-regions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Sub-region created successfully"))
                .andExpect(jsonPath("$.data.name").value("Southeast Asia"));
    }

    @Test
    @DisplayName("GET /api/v1/sub-regions - Should return page of sub-regions")
    void getAll_ShouldReturnPage() throws Exception {
        SubRegionResponse response =
                SubRegionResponse.builder().id("1").name("Southeast Asia").build();
        PageResponse<SubRegionResponse> pageResponse =
                PageResponse.<SubRegionResponse>builder()
                        .data(List.of(response))
                        .totalElements(1)
                        .build();
        given(subRegionService.getAll(any(SubRegionQueryRequest.class))).willReturn(pageResponse);
        mockMvc.perform(get("/api/v1/sub-regions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.data[0].name").value("Southeast Asia"));
    }

    @Test
    @DisplayName("GET /api/v1/sub-regions/{id} - Should return sub-region")
    void getById_ShouldReturnSuccess() throws Exception {
        SubRegionResponse response =
                SubRegionResponse.builder().id("1").name("Southeast Asia").build();
        given(subRegionService.getById("1")).willReturn(response);
        mockMvc.perform(get("/api/v1/sub-regions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Southeast Asia"));
    }

    @Test
    @DisplayName("PUT /api/v1/sub-regions/{id} - Should update sub-region")
    void update_ShouldReturnSuccess() throws Exception {
        SubRegionRequest request = new SubRegionRequest("New Name", "region-1");
        SubRegionResponse response = SubRegionResponse.builder().id("1").name("New Name").build();
        given(subRegionService.update(eq("1"), any(SubRegionRequest.class))).willReturn(response);
        mockMvc.perform(
                        put("/api/v1/sub-regions/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Sub-region updated successfully"))
                .andExpect(jsonPath("$.data.name").value("New Name"));
    }

    @Test
    @DisplayName("DELETE /api/v1/sub-regions/{id} - Should delete sub-region")
    void delete_ShouldReturnSuccess() throws Exception {
        mockMvc.perform(delete("/api/v1/sub-regions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Sub-region deleted successfully"));
    }
}
