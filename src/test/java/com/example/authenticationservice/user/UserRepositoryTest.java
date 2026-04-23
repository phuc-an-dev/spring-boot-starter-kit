package com.example.authenticationservice.user;

import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.testdata.entity.UserTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@EnableJpaAuditing
@ActiveProfiles("test")
@DisplayName("UserRepository Tests")
class UserRepositoryTest {
    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private UserRepository userRepository;
    private User testUser;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        testUser = UserTestBuilder.aUser().build();
        entityManager.persistAndFlush(testUser);
        entityManager.clear();
    }

    @Nested
    @DisplayName("findById() Tests")
    class FindByIdTests {
        @Test
        @DisplayName("Should return user when ID exists")
        void givenExistingId_whenFindById_thenReturnUser() {
            // When
            Optional<User> result = userRepository.findById(testUser.getId());
            // Then
            assertThat(result).isPresent();
            assertThat(result.get().getEmail()).isEqualTo(testUser.getEmail());
            assertThat(result.get().getPassword()).isEqualTo(testUser.getPassword());
        }

        @Test
        @DisplayName("Should load role and permissions eagerly")
        void givenExistingId_whenFindById_thenLoadRoleAndPermissionsEagerly() {
            // When
            Optional<User> result = userRepository.findById(testUser.getId());
            // Then
            assertThat(result).isPresent();
            User user = result.get();
            assertThat(user.getRole()).isNotNull();
            assertThat(user.getRole().getPermissions()).isNotEmpty();
            assertThat(user.getRole().getPermissions())
                    .hasSize(testUser.getRole().getPermissions().size());
        }

        @Test
        @DisplayName("Should return empty when ID does not exist")
        void givenNonExistentId_whenFindById_thenReturnEmpty() {
            // When
            Optional<User> result = userRepository.findById("non-existent-id");
            // Then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByEmail() Tests")
    class FindByEmailTests {
        @Test
        @DisplayName("Should return user when email exists")
        void givenExistingEmail_whenFindByEmail_thenReturnUser() {
            // When
            Optional<User> result = userRepository.findByEmail(testUser.getEmail());
            // Then
            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(testUser.getId());
            assertThat(result.get().getEmail()).isEqualTo(testUser.getEmail());
        }

        @Test
        @DisplayName("Should load role and permissions eagerly")
        void givenExistingEmail_whenFindByEmail_thenLoadRoleAndPermissionsEagerly() {
            // When
            Optional<User> result = userRepository.findByEmail(testUser.getEmail());
            // Then
            assertThat(result).isPresent();
            User user = result.get();
            assertThat(user.getRole()).isNotNull();
            assertThat(user.getRole().getPermissions()).isNotEmpty();
        }

        @Test
        @DisplayName("Should return empty when email does not exist")
        void givenNonExistentEmail_whenFindByEmail_thenReturnEmpty() {
            // When
            Optional<User> result = userRepository.findByEmail("nonexistent@example.com");
            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return empty when email is null")
        void givenNullEmail_whenFindByEmail_thenReturnEmpty() {
            // When
            Optional<User> result = userRepository.findByEmail(null);
            // Then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("existsByEmail() Tests")
    class ExistsByEmailTests {
        @Test
        @DisplayName("Should return true when email exists")
        void givenExistingEmail_whenExistsByEmail_thenReturnTrue() {
            // When
            Boolean exists = userRepository.existsByEmail(testUser.getEmail());
            // Then
            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("Should return false when email does not exist")
        void givenNonExistentEmail_whenExistsByEmail_thenReturnFalse() {
            // When
            Boolean exists = userRepository.existsByEmail("nonexistent@example.com");
            // Then
            assertThat(exists).isFalse();
        }

        @Test
        @DisplayName("Should return false when database is empty")
        void givenEmptyDatabase_whenExistsByEmail_thenReturnFalse() {
            // Given
            userRepository.deleteAll();
            entityManager.flush();
            // When
            Boolean exists = userRepository.existsByEmail(testUser.getEmail());
            // Then
            assertThat(exists).isFalse();
        }
    }

    @Nested
    @DisplayName("save() Tests")
    class SaveTests {
        @Test
        @DisplayName("Should persist new user and generate ID")
        void givenNewUser_whenSave_thenPersistWithGeneratedId() {
            // Given
            User newUser =
                    User.builder()
                            .email("newuser@example.com")
                            .password("password123")
                            .role(Role.USER)
                            .build();
            // When
            User savedUser = userRepository.save(newUser);
            entityManager.flush();
            entityManager.clear();
            // Then
            assertThat(savedUser.getId()).isNotNull();
            assertThat(savedUser.getCreatedAt()).isNotNull();
            Optional<User> foundUser = userRepository.findById(savedUser.getId());
            assertThat(foundUser).isPresent();
            assertThat(foundUser.get().getEmail()).isEqualTo("newuser@example.com");
        }

        @Test
        @DisplayName("Should update existing user")
        void givenExistingUser_whenSave_thenUpdateUser() {
            // Given
            testUser.setPassword("newPassword456");
            testUser.setRole(Role.ADMIN);
            // When
            User updatedUser = userRepository.save(testUser);
            entityManager.flush();
            entityManager.clear();
            // Then
            Optional<User> foundUser = userRepository.findById(testUser.getId());
            assertThat(foundUser).isPresent();
            assertThat(foundUser.get().getPassword()).isEqualTo("newPassword456");
            assertThat(foundUser.get().getRole()).isEqualTo(Role.ADMIN);
            assertThat(foundUser.get().getUpdatedAt()).isNotNull();
        }
    }

    @Nested
    @DisplayName("delete() Tests")
    class DeleteTests {
        @Test
        @DisplayName("Should remove user from database")
        void givenExistingUser_whenDeleteById_thenRemoveUser() {
            // Given
            String userId = testUser.getId();
            // When
            userRepository.deleteById(userId);
            entityManager.flush();
            // Then
            Optional<User> foundUser = userRepository.findById(userId);
            assertThat(foundUser).isEmpty();
        }

        @Test
        @DisplayName("Should not throw error when deleting non-existent user")
        void givenNonExistentId_whenDeleteById_thenNoError() {
            // When & Then
            userRepository.deleteById("non-existent-id");
            // No exception should be thrown
        }

        @Test
        @DisplayName("Should delete all users")
        void givenMultipleUsers_whenDeleteAll_thenRemoveAllUsers() {
            // Given
            User user2 =
                    User.builder()
                            .email("user2@example.com")
                            .password("password456")
                            .role(Role.USER)
                            .build();
            entityManager.persist(user2);
            entityManager.flush();
            // When
            userRepository.deleteAll();
            entityManager.flush();
            // Then
            List<User> userList = userRepository.findAll();
            assertThat(userList).isEmpty();
        }
    }

    @Nested
    @DisplayName("findAll() Tests")
    class FindAllTests {
        @Test
        @DisplayName("Should return all users")
        void givenMultipleUsers_whenFindAll_thenReturnAllUsers() {
            // Given
            User user2 =
                    User.builder()
                            .email("user2@example.com")
                            .password("password456")
                            .role(Role.ADMIN)
                            .build();
            entityManager.persist(user2);
            entityManager.flush();
            entityManager.clear();
            // When
            List<User> userList = userRepository.findAll();
            // Then
            assertThat(userList).hasSize(2);
            assertThat(userList)
                    .extracting(User::getEmail)
                    .containsExactlyInAnyOrder(testUser.getEmail(), "user2@example.com");
        }

        @Test
        @DisplayName("Should load roles and permissions eagerly for all users")
        void givenMultipleUsers_whenFindAll_thenLoadRolesAndPermissionsEagerly() {
            // Given
            User user2 =
                    User.builder()
                            .email("user2@example.com")
                            .password("password456")
                            .role(Role.ADMIN)
                            .build();
            entityManager.persist(user2);
            entityManager.flush();
            entityManager.clear();
            // When
            List<User> userList = userRepository.findAll();
            // Then
            assertThat(userList)
                    .allSatisfy(
                            user -> {
                                assertThat(user.getRole()).isNotNull();
                                assertThat(user.getRole().getPermissions()).isNotEmpty();
                            });
        }

        @Test
        @DisplayName("Should return empty list when database is empty")
        void givenEmptyDatabase_whenFindAll_thenReturnEmptyList() {
            // Given
            userRepository.deleteAll();
            entityManager.flush();
            // When
            List<User> userList = userRepository.findAll();
            // Then
            assertThat(userList).isEmpty();
        }

        @Test
        @DisplayName("Should return single user")
        void givenSingleUser_whenFindAll_thenReturnOneUser() {
            // When
            List<User> userList = userRepository.findAll();
            // Then
            assertThat(userList).hasSize(1);
            assertThat(userList.get(0).getEmail()).isEqualTo(testUser.getEmail());
        }
    }

    @Nested
    @DisplayName("count() Tests")
    class CountTests {
        @Test
        @DisplayName("Should return correct count of users")
        void givenMultipleUsers_whenCount_thenReturnCorrectCount() {
            // Given
            User user2 =
                    User.builder()
                            .email("user2@example.com")
                            .password("password456")
                            .role(Role.USER)
                            .build();
            User user3 =
                    User.builder()
                            .email("user3@example.com")
                            .password("password789")
                            .role(Role.ADMIN)
                            .build();
            entityManager.persist(user2);
            entityManager.persist(user3);
            entityManager.flush();
            // When
            long count = userRepository.count();
            // Then
            assertThat(count).isEqualTo(3);
        }

        @Test
        @DisplayName("Should return zero when database is empty")
        void givenEmptyDatabase_whenCount_thenReturnZero() {
            // Given
            userRepository.deleteAll();
            entityManager.flush();
            // When
            long count = userRepository.count();
            // Then
            assertThat(count).isZero();
        }
    }
}
