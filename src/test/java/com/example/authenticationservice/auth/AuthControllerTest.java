package com.example.authenticationservice.auth;

import com.example.authenticationservice.auth.dto.LoginRequest;
import com.example.authenticationservice.auth.dto.LoginResponse;
import com.example.authenticationservice.testdata.request.LoginRequestTestBuilder;
import com.example.authenticationservice.testdata.request.UserRequestTestBuilder;
import com.example.authenticationservice.testdata.response.LoginResponseTestBuilder;
import com.example.authenticationservice.testdata.response.UserResponseTestBuilder;
import com.example.authenticationservice.user.dto.UserRequest;
import com.example.authenticationservice.user.dto.UserResponse;
import com.example.authenticationservice.verification.UserVerificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AuthController Test")
public class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private UserVerificationService userVerificationService;

    @Nested
    @DisplayName("POST /api/v1/auths/login")
    class LoginTests {
        @Test
        @DisplayName("Should return 200 and LoginResponse when credentials are valid")
        void givenValidCredential_whenLogin_thenReturn200AndResponse() throws Exception {
            // Given
            LoginRequest request = LoginRequestTestBuilder.aValidLoginRequest().build();
            LoginResponse expectedResponse = LoginResponseTestBuilder.aValidLoginResponse().build();
            given(authService.login(any(LoginRequest.class))).willReturn(expectedResponse);
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Success"))
                    .andExpect(jsonPath("$.data.authenticated").value(true))
                    .andExpect(jsonPath("$.data.token").exists());
            then(authService).should().login(any(LoginRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when email is blank")
        void givenRequestWithBlankEmail_whenLogin_thenReturn400() throws Exception {
            // Given
            LoginRequest request =
                    LoginRequest.builder().email("").password("ValidPassword123!").build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Email is required"))
                    .andExpect(jsonPath("$.errorCode").value(102))
                    .andExpect(jsonPath("$.success").value(false));
            then(authService).should(never()).login(any(LoginRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when email is null")
        void givenRequestWithNullEmail_whenLogin_thenReturn400() throws Exception {
            // Given
            LoginRequest request =
                    LoginRequest.builder().email(null).password("ValidPassword123!").build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).login(any(LoginRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when email format is invalid")
        void givenInvalidEmail_whenLogin_thenReturn400() throws Exception {
            // Given
            LoginRequest request =
                    LoginRequest.builder()
                            .email("invalid-email")
                            .password("ValidPassword123!")
                            .build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).login(any(LoginRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when password is blank")
        void givenRequestWithBlankPassword_whenLogin_thenReturn400() throws Exception {
            // Given
            LoginRequest request =
                    LoginRequest.builder().email("user@example.com").password("").build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).login(any(LoginRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when password is null")
        void givenRequestWithNullPassword_whenLogin_thenReturn400() throws Exception {
            // Given
            LoginRequest request =
                    LoginRequest.builder().email("user@example.com").password(null).build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).login(any(LoginRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when request body is empty")
        void givenRequestWithEmptyBody_whenLogin_thenReturn400() throws Exception {
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/login")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("{}"))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).login(any(LoginRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when Content-Type is missing")
        void shouldReturn400WhenContentTypeIsMissing() throws Exception {
            // Given
            LoginRequest request = LoginRequestTestBuilder.aValidLoginRequest().build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/login")
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).login(any(LoginRequest.class));
        }
    }

    @Nested
    @DisplayName("POST /api/v1/auths/register")
    class RegisterTests {
        @Test
        @DisplayName("Should return 200 and UserResponse when registration is successful")
        void givenValidRequest_whenRegister_thenReturn200AndResponse() throws Exception {
            // Given
            UserRequest request = UserRequestTestBuilder.aValidUserRequest().build();
            UserResponse expectedResponse = UserResponseTestBuilder.aUserResponse().build();
            given(authService.register(any(UserRequest.class))).willReturn(expectedResponse);
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Success"))
                    .andExpect(jsonPath("$.data.id").exists())
                    .andExpect(jsonPath("$.data.email").exists())
                    .andExpect(jsonPath("$.data.role").exists());
            then(authService).should().register(any(UserRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when email is blank")
        void givenRequestWithBlankEmail_thenRegister_thenReturn400() throws Exception {
            // Given
            UserRequest request =
                    UserRequest.builder().email("").password("ValidPassword123!").build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).register(any(UserRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when email is null")
        void shouldReturn400WhenEmailIsNull() throws Exception {
            // Given
            UserRequest request =
                    UserRequest.builder().email(null).password("ValidPassword123!").build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).register(any(UserRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when email format is invalid")
        void shouldReturn400WhenEmailFormatIsInvalid() throws Exception {
            // Given
            UserRequest request =
                    UserRequest.builder()
                            .email("not-an-email")
                            .password("ValidPassword123!")
                            .build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).register(any(UserRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when password is blank")
        void shouldReturn400WhenPasswordIsBlank() throws Exception {
            // Given
            UserRequest request =
                    UserRequest.builder().email("user@example.com").password("").build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).register(any(UserRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when password is null")
        void shouldReturn400WhenPasswordIsNull() throws Exception {
            // Given
            UserRequest request =
                    UserRequest.builder().email("user@example.com").password(null).build();
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).register(any(UserRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when request body is empty")
        void shouldReturn400WhenRequestBodyIsEmpty() throws Exception {
            // When & Then
            mockMvc.perform(
                            post("/api/v1/auths/register")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("{}"))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
            then(authService).should(never()).register(any(UserRequest.class));
        }
    }
}
