package com.example.authenticationservice.user;

import com.example.authenticationservice.global.config.UserContext;
import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.testdata.constant.TestConstants;
import com.example.authenticationservice.user.dto.EmployeeRequest;
import com.example.authenticationservice.user.dto.UserResponse;
import com.example.authenticationservice.user.dto.filter.UserQueryRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(
        addFilters = false) // Tạm thời tắt filter để tập trung test logic Controller & Resolver
@DisplayName("UserController Tests")
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private UserService userService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/v1/users - Should return list of users")
    void getAllUsers_ShouldReturnPage() throws Exception {
        UserResponse response =
                UserResponse.builder()
                        .id(TestConstants.USER_ID)
                        .email(TestConstants.VALID_EMAIL)
                        .build();
        PageResponse<UserResponse> pageResponse =
                new PageResponse<>(
                        new org.springframework.data.domain.PageImpl<>(List.of(response)));
        given(userService.getAllUsers(any(UserQueryRequest.class), anyString(), any(Role.class)))
                .willReturn(pageResponse);
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.data[0].id").value(TestConstants.USER_ID));
    }

    @Test
    @DisplayName("POST /api/v1/users/employees - Should create employee")
    void createEmployee_ShouldReturnSuccess() throws Exception {
        EmployeeRequest request = new EmployeeRequest(TestConstants.VALID_EMAIL);
        UserResponse response =
                UserResponse.builder().id("new-id").email(TestConstants.VALID_EMAIL).build();
        given(userService.createEmployee(any(EmployeeRequest.class), anyString()))
                .willReturn(response);
        mockMvc.perform(
                        post("/api/v1/users/employees")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Employee created successfully"))
                .andExpect(jsonPath("$.data.id").value("new-id"));
    }

    @Test
    @DisplayName("DELETE /api/v1/users/employees/{id} - Should delete employee")
    void deleteEmployee_ShouldReturnSuccess() throws Exception {
        mockMvc.perform(delete("/api/v1/users/employees/" + TestConstants.USER_ID).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Employee deleted successfully"));
    }

    // Giả lập ArgumentResolver để inject UserContext vào Controller
    @org.springframework.boot.test.context.TestConfiguration
    static class TestConfig implements WebMvcConfigurer {
        @Override
        public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
            resolvers.add(
                    new HandlerMethodArgumentResolver() {
                        @Override
                        public boolean supportsParameter(
                                org.springframework.core.MethodParameter parameter) {
                            return parameter.getParameterType().equals(UserContext.class);
                        }

                        @Override
                        public Object resolveArgument(
                                org.springframework.core.MethodParameter parameter,
                                org.springframework.web.method.support.ModelAndViewContainer
                                        mavContainer,
                                org.springframework.web.context.request.NativeWebRequest webRequest,
                                org.springframework.web.bind.support.WebDataBinderFactory
                                        binderFactory) {
                            return UserContext.builder()
                                    .userId(TestConstants.USER_ID)
                                    .orgId(TestConstants.ORG_ID)
                                    .role(Role.ADMIN)
                                    .build();
                        }
                    });
        }
    }
}
