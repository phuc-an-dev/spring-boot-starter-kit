package com.example.authenticationservice.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.*;

import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.global.exception.ApplicationValidationException;
import com.example.authenticationservice.global.exception.EntityNotFoundException;
import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.testdata.constant.TestConstants;
import com.example.authenticationservice.testdata.entity.UserTestBuilder;
import com.example.authenticationservice.testdata.request.UserRequestTestBuilder;
import com.example.authenticationservice.testdata.response.UserResponseTestBuilder;
import com.example.authenticationservice.user.dto.EmployeeRequest;
import com.example.authenticationservice.user.dto.UpdateEmployeeRequest;
import com.example.authenticationservice.user.dto.UserRequest;
import com.example.authenticationservice.user.dto.UserResponse;
import com.example.authenticationservice.user.dto.filter.UserQueryRequest;
import com.example.authenticationservice.verification.UserVerificationService;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private UserMapper userMapper;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserVerificationService userVerificationService;
    @InjectMocks private UserService userService;

    // ─────────────────────────────── getAllUsers ───────────────────────────────
    @Nested
    @DisplayName("getAllUsers() - Basic Tests")
    class GetAllUsersTests {
        @Test
        @DisplayName("Should return page of users with no filters")
        void givenNoFilters_whenGetAllUsers_thenReturnPageOfUsers() {
            UserQueryRequest request = new UserQueryRequest();
            User user = UserTestBuilder.aUser().withId().build();
            UserResponse userResponse = UserResponseTestBuilder.aUserResponse().build();
            Page<User> userPage = new PageImpl<>(List.of(user), PageRequest.of(0, 10), 1);
            given(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .willReturn(userPage);
            given(userMapper.toUserResponse(user)).willReturn(userResponse);
            PageResponse<UserResponse> result = userService.getAllUsers(request, null, Role.ADMIN);
            assertThat(result.getData()).hasSize(1);
            assertThat(result.getData().get(0)).isEqualTo(userResponse);
        }

        @Test
        @DisplayName("Should return empty page when no users match")
        void givenEmptyDatabase_whenGetAllUsers_thenReturnEmptyPage() {
            Page<User> emptyPage =
                    new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
            given(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .willReturn(emptyPage);
            PageResponse<UserResponse> result =
                    userService.getAllUsers(new UserQueryRequest(), null, Role.ADMIN);
            assertThat(result.getData()).isEmpty();
            assertThat(result.getTotalElements()).isZero();
        }

        @Test
        @DisplayName("Should map each user entity to UserResponse")
        void givenMultipleUsers_whenGetAllUsers_thenMapEachUser() {
            User user1 = UserTestBuilder.aUser().withId().build();
            User user2 = UserTestBuilder.aUser().withId().build();
            UserResponse r1 = UserResponseTestBuilder.aUserResponse().build();
            UserResponse r2 = UserResponseTestBuilder.aUserResponse().build();
            Page<User> userPage = new PageImpl<>(List.of(user1, user2), PageRequest.of(0, 10), 2);
            given(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .willReturn(userPage);
            given(userMapper.toUserResponse(user1)).willReturn(r1);
            given(userMapper.toUserResponse(user2)).willReturn(r2);
            PageResponse<UserResponse> result =
                    userService.getAllUsers(new UserQueryRequest(), null, Role.ADMIN);
            assertThat(result.getData()).hasSize(2);
            then(userMapper).should(times(2)).toUserResponse(any(User.class));
        }
    }

    @Nested
    @DisplayName("getAllUsers() - Role Scoping Tests")
    class GetAllUsersScopingTests {
        @Test
        @DisplayName("ADMIN should see all users - no org filter forced")
        void givenAdminRole_whenGetAllUsers_thenNoScopeFilterForced() {
            UserQueryRequest request = new UserQueryRequest();
            Page<User> emptyPage =
                    new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
            given(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .willReturn(emptyPage);
            userService.getAllUsers(request, null, Role.ADMIN);
            // organizationId and role in request must remain untouched by service
            assertThat(request.getOrganizationId()).isBlank();
            assertThat(request.getRole()).isBlank();
        }

        @Test
        @DisplayName("MANAGER should see only USER role in same org")
        void givenManagerRole_whenGetAllUsers_thenScopeOverriddenWithOrgAndUserRole() {
            UserQueryRequest request = new UserQueryRequest();
            Page<User> emptyPage =
                    new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
            given(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .willReturn(emptyPage);
            userService.getAllUsers(request, TestConstants.ORG_ID, Role.MANAGER);
            assertThat(request.getOrganizationId()).isEqualTo(TestConstants.ORG_ID);
            assertThat(request.getRole()).isEqualTo(Role.USER.name());
        }

        @Test
        @DisplayName(
                "MANAGER should not be able to bypass scope by setting different org in request")
        void
                givenManagerRole_whenGetAllUsersWithDifferentOrgInRequest_thenScopeOverriddenWithCallerOrg() {
            UserQueryRequest request = new UserQueryRequest();
            request.setOrganizationId(
                    TestConstants.OTHER_ORG_ID); // attacker tries to see other org
            Page<User> emptyPage =
                    new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
            given(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .willReturn(emptyPage);
            userService.getAllUsers(request, TestConstants.ORG_ID, Role.MANAGER);
            assertThat(request.getOrganizationId()).isEqualTo(TestConstants.ORG_ID);
        }
    }

    // ─────────────────────────────── createEmployee ───────────────────────────
    @Nested
    @DisplayName("createEmployee() Tests")
    class CreateEmployeeTests {
        @Test
        @DisplayName("Should auto-inherit organizationId from caller")
        void givenManagerOrgId_whenCreateEmployee_thenUserHasManagerOrgId() {
            EmployeeRequest request = new EmployeeRequest(TestConstants.EMPLOYEE_EMAIL);
            User savedUser =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.ORG_ID)
                            .build();
            given(passwordEncoder.encode(anyString())).willReturn(TestConstants.ENCODED_PASSWORD);
            given(userRepository.save(any(User.class))).willReturn(savedUser);
            given(userMapper.toUserResponse(savedUser))
                    .willReturn(UserResponseTestBuilder.aUserResponse().build());
            userService.createEmployee(request, TestConstants.ORG_ID);
            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            then(userRepository).should().save(captor.capture());
            assertThat(captor.getValue().getOrganizationId()).isEqualTo(TestConstants.ORG_ID);
        }

        @Test
        @DisplayName("Should auto-generate password (not blank)")
        void givenValidEmail_whenCreateEmployee_thenPasswordAutoGenerated() {
            EmployeeRequest request = new EmployeeRequest(TestConstants.EMPLOYEE_EMAIL);
            User savedUser =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.ORG_ID)
                            .build();
            given(passwordEncoder.encode(anyString())).willReturn(TestConstants.ENCODED_PASSWORD);
            given(userRepository.save(any(User.class))).willReturn(savedUser);
            given(userMapper.toUserResponse(savedUser))
                    .willReturn(UserResponseTestBuilder.aUserResponse().build());
            userService.createEmployee(request, TestConstants.ORG_ID);
            ArgumentCaptor<String> passwordCaptor = ArgumentCaptor.forClass(String.class);
            then(passwordEncoder).should().encode(passwordCaptor.capture());
            assertThat(passwordCaptor.getValue()).isNotBlank();
        }

        @Test
        @DisplayName("Should send verification email after create")
        void givenValidRequest_whenCreateEmployee_thenVerificationEmailSent() {
            EmployeeRequest request = new EmployeeRequest(TestConstants.EMPLOYEE_EMAIL);
            User savedUser =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.ORG_ID)
                            .build();
            given(passwordEncoder.encode(anyString())).willReturn(TestConstants.ENCODED_PASSWORD);
            given(userRepository.save(any(User.class))).willReturn(savedUser);
            given(userMapper.toUserResponse(savedUser))
                    .willReturn(UserResponseTestBuilder.aUserResponse().build());
            userService.createEmployee(request, TestConstants.ORG_ID);
            then(userVerificationService).should().sendVerifiedCode(savedUser.getEmail());
        }

        @Test
        @DisplayName("Should assign role USER to created employee")
        void givenValidRequest_whenCreateEmployee_thenRoleIsUser() {
            EmployeeRequest request = new EmployeeRequest(TestConstants.EMPLOYEE_EMAIL);
            User savedUser =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.ORG_ID)
                            .build();
            given(passwordEncoder.encode(anyString())).willReturn(TestConstants.ENCODED_PASSWORD);
            given(userRepository.save(any(User.class))).willReturn(savedUser);
            given(userMapper.toUserResponse(savedUser))
                    .willReturn(UserResponseTestBuilder.aUserResponse().build());
            userService.createEmployee(request, TestConstants.ORG_ID);
            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            then(userRepository).should().save(captor.capture());
            assertThat(captor.getValue().getRole()).isEqualTo(Role.USER);
        }

        @Test
        @DisplayName("Should throw ApplicationValidationException when email already exists")
        void givenDuplicateEmail_whenCreateEmployee_thenThrowApplicationValidationException() {
            EmployeeRequest request = new EmployeeRequest(TestConstants.EMPLOYEE_EMAIL);
            given(passwordEncoder.encode(anyString())).willReturn(TestConstants.ENCODED_PASSWORD);
            given(userRepository.save(any(User.class)))
                    .willThrow(DataIntegrityViolationException.class);
            assertThatThrownBy(() -> userService.createEmployee(request, TestConstants.ORG_ID))
                    .isInstanceOf(ApplicationValidationException.class);
            then(userVerificationService).shouldHaveNoInteractions();
        }
    }

    // ─────────────────────────────── deleteEmployee ───────────────────────────
    @Nested
    @DisplayName("deleteEmployee() Tests")
    class DeleteEmployeeTests {
        @Test
        @DisplayName("Should soft delete user when in same org")
        void givenUserInSameOrg_whenDeleteEmployee_thenSoftDeleted() {
            User user =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.ORG_ID)
                            .build();
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.of(user));
            given(userRepository.save(user)).willReturn(user);
            userService.deleteEmployee(TestConstants.USER_ID, TestConstants.ORG_ID);
            assertThat(user.getIsDeleted()).isTrue();
            then(userRepository).should().save(user);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when user is in different org")
        void givenUserInDifferentOrg_whenDeleteEmployee_thenThrowEntityNotFoundException() {
            User user =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.OTHER_ORG_ID)
                            .build();
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.of(user));
            assertThatThrownBy(
                            () ->
                                    userService.deleteEmployee(
                                            TestConstants.USER_ID, TestConstants.ORG_ID))
                    .isInstanceOf(EntityNotFoundException.class);
            then(userRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when user has no org")
        void givenUserWithNullOrg_whenDeleteEmployee_thenThrowEntityNotFoundException() {
            User user = UserTestBuilder.aUser().withId().build(); // no organizationId
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.of(user));
            assertThatThrownBy(
                            () ->
                                    userService.deleteEmployee(
                                            TestConstants.USER_ID, TestConstants.ORG_ID))
                    .isInstanceOf(EntityNotFoundException.class);
            then(userRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when user not found")
        void givenNonExistentUser_whenDeleteEmployee_thenThrowEntityNotFoundException() {
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.empty());
            assertThatThrownBy(
                            () ->
                                    userService.deleteEmployee(
                                            TestConstants.USER_ID, TestConstants.ORG_ID))
                    .isInstanceOf(EntityNotFoundException.class);
        }
    }

    // ─────────────────────────────── updateEmployee ───────────────────────────
    @Nested
    @DisplayName("updateEmployee() Tests")
    class UpdateEmployeeTests {
        @Test
        @DisplayName("Should update role when user is in same org")
        void givenUserInSameOrg_whenUpdateEmployee_thenRoleUpdated() {
            User user =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.ORG_ID)
                            .build();
            User savedUser =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.ORG_ID)
                            .withManagerRole()
                            .build();
            UpdateEmployeeRequest request = new UpdateEmployeeRequest(Role.MANAGER);
            UserResponse expected = UserResponseTestBuilder.aUserResponse().build();
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.of(user));
            given(userRepository.save(user)).willReturn(savedUser);
            given(userMapper.toUserResponse(savedUser)).willReturn(expected);
            UserResponse result =
                    userService.updateEmployee(
                            TestConstants.USER_ID, request, TestConstants.ORG_ID);
            assertThat(result).isEqualTo(expected);
            assertThat(user.getRole()).isEqualTo(Role.MANAGER);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when user is in different org")
        void givenUserInDifferentOrg_whenUpdateEmployee_thenThrowEntityNotFoundException() {
            User user =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.OTHER_ORG_ID)
                            .build();
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.of(user));
            assertThatThrownBy(
                            () ->
                                    userService.updateEmployee(
                                            TestConstants.USER_ID,
                                            new UpdateEmployeeRequest(Role.MANAGER),
                                            TestConstants.ORG_ID))
                    .isInstanceOf(EntityNotFoundException.class);
            then(userRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when user has no org")
        void givenUserWithNullOrg_whenUpdateEmployee_thenThrowEntityNotFoundException() {
            User user = UserTestBuilder.aUser().withId().build();
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.of(user));
            assertThatThrownBy(
                            () ->
                                    userService.updateEmployee(
                                            TestConstants.USER_ID,
                                            new UpdateEmployeeRequest(Role.MANAGER),
                                            TestConstants.ORG_ID))
                    .isInstanceOf(EntityNotFoundException.class);
        }
    }

    // ──────────────────────── resendVerificationForEmployee ───────────────────
    @Nested
    @DisplayName("resendVerificationForEmployee() Tests")
    class ResendVerificationTests {
        @Test
        @DisplayName("Should resend verification when user is in same org")
        void givenUserInSameOrg_whenResendVerification_thenVerificationServiceCalled() {
            User user =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.ORG_ID)
                            .build();
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.of(user));
            userService.resendVerificationForEmployee(TestConstants.USER_ID, TestConstants.ORG_ID);
            then(userVerificationService).should().sendVerifiedCode(user.getEmail());
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when user is in different org")
        void givenUserInDifferentOrg_whenResendVerification_thenThrowEntityNotFoundException() {
            User user =
                    UserTestBuilder.aUser()
                            .withId()
                            .withOrganizationId(TestConstants.OTHER_ORG_ID)
                            .build();
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.of(user));
            assertThatThrownBy(
                            () ->
                                    userService.resendVerificationForEmployee(
                                            TestConstants.USER_ID, TestConstants.ORG_ID))
                    .isInstanceOf(EntityNotFoundException.class);
            then(userVerificationService).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when user not found")
        void givenNonExistentUser_whenResendVerification_thenThrowEntityNotFoundException() {
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.empty());
            assertThatThrownBy(
                            () ->
                                    userService.resendVerificationForEmployee(
                                            TestConstants.USER_ID, TestConstants.ORG_ID))
                    .isInstanceOf(EntityNotFoundException.class);
            then(userVerificationService).shouldHaveNoInteractions();
        }
    }

    // ─────────────────────────────── existing tests ───────────────────────────
    @Nested
    @DisplayName("create() Tests")
    class CreateTests {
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
        @DisplayName("Should create user successfully when valid request")
        void givenValidRequest_whenCreate_thenReturnUserResponse() {
            UserResponse expectedResponse = UserResponseTestBuilder.aUserResponse().build();
            given(passwordEncoder.encode(anyString())).willReturn(savedUser.getPassword());
            given(userRepository.save(any(User.class))).willReturn(savedUser);
            given(userMapper.toUserResponse(savedUser)).willReturn(expectedResponse);
            UserResponse result = userService.create(request);
            assertThat(result).isEqualTo(expectedResponse);
        }

        @Test
        @DisplayName("Should throw ApplicationValidationException when email already exists")
        void givenDuplicateEmail_whenCreate_thenThrowApplicationValidationException() {
            given(passwordEncoder.encode(anyString())).willReturn(savedUser.getPassword());
            given(userRepository.save(any(User.class)))
                    .willThrow(DataIntegrityViolationException.class);
            assertThatThrownBy(() -> userService.create(request))
                    .isInstanceOf(ApplicationValidationException.class);
        }
    }

    @Nested
    @DisplayName("getUser() Tests")
    class GetUserTests {
        @Test
        @DisplayName("Should return user when ID exists")
        void givenExistingId_whenGetUser_thenReturnUserResponse() {
            User user = UserTestBuilder.aUser().withId().build();
            UserResponse expected = UserResponseTestBuilder.aUserResponse().build();
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.of(user));
            given(userMapper.toUserResponse(user)).willReturn(expected);
            assertThat(userService.getUser(TestConstants.USER_ID)).isEqualTo(expected);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when ID does not exist")
        void givenNonExistentId_whenGetUser_thenThrowEntityNotFoundException() {
            given(userRepository.findById("non-existent")).willReturn(Optional.empty());
            assertThatThrownBy(() -> userService.getUser("non-existent"))
                    .isInstanceOf(EntityNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteUser() Tests")
    class DeleteUserTests {
        @Test
        @DisplayName("Should soft delete user when ID exists")
        void givenExistingId_whenDeleteUser_thenSetIsDeletedTrue() {
            User user = UserTestBuilder.aUser().withId().build();
            given(userRepository.findById(TestConstants.USER_ID)).willReturn(Optional.of(user));
            given(userRepository.save(user)).willReturn(user);
            userService.deleteUser(TestConstants.USER_ID);
            assertThat(user.getIsDeleted()).isTrue();
            then(userRepository).should().save(user);
        }

        @Test
        @DisplayName("Should throw EntityNotFoundException when ID does not exist")
        void givenNonExistentId_whenDeleteUser_thenThrowEntityNotFoundException() {
            given(userRepository.findById("non-existent")).willReturn(Optional.empty());
            assertThatThrownBy(() -> userService.deleteUser("non-existent"))
                    .isInstanceOf(EntityNotFoundException.class);
            then(userRepository).should(never()).save(any());
        }
    }
}
