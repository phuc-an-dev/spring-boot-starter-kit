package com.example.authenticationservice.auth;

import com.example.authenticationservice.auth.dto.LoginRequest;
import com.example.authenticationservice.auth.dto.LoginResponse;
import com.example.authenticationservice.global.enums.ErrorCode;
import com.example.authenticationservice.global.exception.ApplicationException;
import com.example.authenticationservice.testdata.constant.TestConstants;
import com.example.authenticationservice.testdata.entity.UserTestBuilder;
import com.example.authenticationservice.testdata.request.LoginRequestTestBuilder;
import com.example.authenticationservice.testdata.request.UserRequestTestBuilder;
import com.example.authenticationservice.testdata.response.UserResponseTestBuilder;
import com.example.authenticationservice.token.CookieService;
import com.example.authenticationservice.token.TokenRevocationService;
import com.example.authenticationservice.token.TokenService;
import com.example.authenticationservice.user.User;
import com.example.authenticationservice.user.UserMapper;
import com.example.authenticationservice.user.UserRepository;
import com.example.authenticationservice.user.dto.UserRequest;
import com.example.authenticationservice.user.dto.UserResponse;
import com.example.authenticationservice.verification.UserVerificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
public class AuthServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private UserVerificationService userVerificationService;
    @Mock
    private TokenService tokenService;
    @Mock
    private CookieService cookieService;
    @Mock
    private TokenRevocationService tokenRevocationService;
    @InjectMocks
    private AuthService authService;

    @Nested
    @DisplayName("Register Method")
    class RegisterTests {
        UserRequest request;
        User mappedUser;
        User savedUser;

        @BeforeEach
        void setUp() {
            request = UserRequestTestBuilder.aValidUserRequest().build();
            mappedUser = UserTestBuilder.aUser().build();
            savedUser =
                    UserTestBuilder.aUser().withId().withUserRole().withEncodedPassword().build();
            given(userMapper.toUser(request)).willReturn(mappedUser);
        }

        @Test
        @DisplayName("Shơuld register successfully when valid request")
        void givenValidUserRequest_whenRegister_thenReturnUserResponse() {
            // Given
            UserResponse expectedResponse = UserResponseTestBuilder.aUserResponse().build();
            given(passwordEncoder.encode(request.getPassword()))
                    .willReturn(savedUser.getPassword());
            given(userRepository.save(any(User.class))).willReturn(savedUser);
            given(userMapper.toUserResponse(savedUser)).willReturn(expectedResponse);
            // When
            UserResponse actualResponse = authService.register(request);
            // Then
            assertThat(actualResponse).isEqualTo(expectedResponse);
            then(userMapper).should().toUser(request);
            then(passwordEncoder).should().encode(request.getPassword());
            then(userRepository)
                    .should()
                    .save(
                            argThat(
                                    user -> {
                                        assertThat(user.getRole()).isEqualTo(savedUser.getRole());
                                        assertThat(user.getIsVerified())
                                                .isEqualTo(savedUser.getIsVerified());
                                        assertThat(user.getPassword())
                                                .isEqualTo(savedUser.getPassword());
                                        return true;
                                    }));
            then(userVerificationService).should().sendVerifiedCode(savedUser.getEmail());
            then(userMapper).should().toUserResponse(savedUser);
        }

        @Test
        @DisplayName(
                "Should throw ApplicationValidationException when register with email already exists")
        void givenExistingEmail_whenRegister_thenThrowApplicationValidationException() {
            // Given
            given(passwordEncoder.encode(request.getPassword()))
                    .willReturn(savedUser.getPassword());
            given(userRepository.save(any(User.class)))
                    .willThrow(new DataIntegrityViolationException(anyString()));
            // When - Then
            assertThatThrownBy(() -> authService.register(request))
                    .isInstanceOf(ApplicationException.class)
                    .hasMessage(TestConstants.EMAIL_ALREADY_EXISTS_MSG)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.VALIDATION_ERROR);
            then(userVerificationService).shouldHaveNoInteractions();
            then(userMapper).should(never()).toUserResponse(any());
        }
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {
        LoginRequest request;

        @BeforeEach
        void setUp() {
            request = LoginRequestTestBuilder.aValidLoginRequest().build();
        }

        @Test
        @DisplayName("Should login successfully when valid login request")
        void givenValidLoginRequest_whenLogin_thenReturnLoginResponse() {
            // Given
            User user = UserTestBuilder.aUser().verified().build();
            given(userRepository.findByEmail(request.getEmail())).willReturn(Optional.of(user));
            given(passwordEncoder.matches(request.getPassword(), user.getPassword()))
                    .willReturn(true);
            given(tokenService.generateAccessToken(user)).willReturn(TestConstants.ACCESS_TOKEN);
            given(tokenService.generateRefreshToken(user)).willReturn(TestConstants.REFRESH_TOKEN);
            // When
            LoginResponse response = authService.login(request);
            // Then
            assertThat(response).isNotNull();
            assertThat(response.isAuthenticated()).isTrue();
            assertThat(response.getToken()).isEqualTo(TestConstants.ACCESS_TOKEN);
            then(userRepository).should().findByEmail(request.getEmail());
            then(passwordEncoder).should().matches(request.getPassword(), user.getPassword());
            then(tokenService).should().generateAccessToken(user);
            then(tokenService).should().generateRefreshToken(user);
            then(cookieService)
                    .should()
                    .addAuthenticationCookie(
                            TestConstants.ACCESS_TOKEN, TestConstants.REFRESH_TOKEN);
        }

        @Test
        @DisplayName(
                "Should throw ApplicationException with AUTHENTICATION_PASSWORD_NOT_MATCHED when login with non existent email")
        void givenNonExistentEmail_whenLogin_thenThrowEntityNotFoundException() {
            // Given
            given(userRepository.findByEmail(request.getEmail())).willReturn(Optional.empty());
            // When - Then
            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(ApplicationException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.AUTHENTICATION_PASSWORD_NOT_MATCHED);
            then(passwordEncoder).should(never()).matches(anyString(), anyString());
        }

        @Test
        @DisplayName("Should throw ApplicationException when login with unverified email")
        void givenUnverifiedUser_whenLogin_thenThrowApplicationException() {
            // Given
            User user = UserTestBuilder.aUser().build();
            given(userRepository.findByEmail(request.getEmail())).willReturn(Optional.of(user));
            // When - Then
            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(ApplicationException.class)
                    .hasMessage(ErrorCode.AUTHENTICATION_ACCOUNT_NOT_VERIFIED.getMessage())
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.AUTHENTICATION_ACCOUNT_NOT_VERIFIED);
            then(userVerificationService).should().sendVerifiedCode(user.getEmail());
            then(passwordEncoder).should(never()).matches(anyString(), anyString());
        }

        @Test
        @DisplayName("Should throw ApplicationException when login with incorrect password")
        void givenIncorrectPassword_whenLogin_thenThrowApplicationException() {
            // Given
            User user = UserTestBuilder.aUser().verified().build();
            given(userRepository.findByEmail(request.getEmail())).willReturn(Optional.of(user));
            given(passwordEncoder.matches(request.getPassword(), user.getPassword()))
                    .willReturn(false);
            // When - Then
            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(ApplicationException.class)
                    .hasMessage(ErrorCode.AUTHENTICATION_PASSWORD_NOT_MATCHED.getMessage())
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.AUTHENTICATION_PASSWORD_NOT_MATCHED);
            then(userVerificationService).should(never()).sendVerifiedCode(user.getEmail());
            then(passwordEncoder).should().matches(request.getPassword(), user.getPassword());
            then(tokenService).should(never()).generateAccessToken(user);
            then(tokenService).should(never()).generateRefreshToken(user);
            then(cookieService).should(never()).addAuthenticationCookie(anyString(), anyString());
        }
    }
}
