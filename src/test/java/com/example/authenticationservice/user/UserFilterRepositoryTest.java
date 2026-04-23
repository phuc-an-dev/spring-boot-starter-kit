package com.example.authenticationservice.user;

import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.testdata.entity.UserTestBuilder;
import com.example.authenticationservice.user.dto.filter.UserQueryRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@EnableJpaAuditing
@ActiveProfiles("test")
@DisplayName("UserRepository Filtering Tests")
class UserFilterRepositoryTest {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        // Org A users
        entityManager.persist(
                UserTestBuilder.aUser()
                        .withEmail("admin@org-a.com")
                        .withOrganizationId("org-a")
                        .withRole(Role.ADMIN)
                        .build());
        entityManager.persist(
                UserTestBuilder.aUser()
                        .withEmail("manager@org-a.com")
                        .withOrganizationId("org-a")
                        .withRole(Role.MANAGER)
                        .build());
        entityManager.persist(
                UserTestBuilder.aUser()
                        .withEmail("user1@org-a.com")
                        .withOrganizationId("org-a")
                        .withRole(Role.USER)
                        .build());
        // Org B users
        entityManager.persist(
                UserTestBuilder.aUser()
                        .withEmail("user2@org-b.com")
                        .withOrganizationId("org-b")
                        .withRole(Role.USER)
                        .build());
        entityManager.flush();
    }

    @Test
    @DisplayName("Filter by organizationId")
    void givenOrgId_whenFindAll_thenReturnOnlyUsersInThatOrg() {
        UserQueryRequest request = new UserQueryRequest();
        request.setOrganizationId("org-a");
        Page<User> result = userRepository.findAll(request.build(), request.getPageable());
        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getContent()).allMatch(u -> "org-a".equals(u.getOrganizationId()));
    }

    @Test
    @DisplayName("Filter by role")
    void givenRole_whenFindAll_thenReturnOnlyUsersWithThatRole() {
        UserQueryRequest request = new UserQueryRequest();
        request.setRole("MANAGER");
        Page<User> result = userRepository.findAll(request.build(), request.getPageable());
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getRole()).isEqualTo(Role.MANAGER);
    }

    @Test
    @DisplayName("Filter by email query (search)")
    void givenQuery_whenFindAll_thenReturnMatchingEmails() {
        UserQueryRequest request = new UserQueryRequest();
        request.setQuery("user"); // matches user1@org-a.com and user2@org-b.com
        Page<User> result = userRepository.findAll(request.build(), request.getPageable());
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent())
                .extracting(User::getEmail)
                .containsExactlyInAnyOrder("user1@org-a.com", "user2@org-b.com");
    }

    @Test
    @DisplayName("Filter by date range")
    void givenDateRange_whenFindAll_thenReturnUsersWithinRange() {
        UserQueryRequest request = new UserQueryRequest();
        LocalDateTime now = LocalDateTime.now();
        request.setFromTime(now.minusHours(1).format(FORMATTER));
        request.setToTime(now.plusHours(1).format(FORMATTER));
        Page<User> result = userRepository.findAll(request.build(), request.getPageable());
        assertThat(result.getContent()).hasSize(4);
    }

    @Test
    @DisplayName("Combined filters")
    void givenMultipleFilters_whenFindAll_thenReturnMatchingUsers() {
        UserQueryRequest request = new UserQueryRequest();
        request.setOrganizationId("org-a");
        request.setRole("USER");
        request.setQuery("user1");
        Page<User> result = userRepository.findAll(request.build(), request.getPageable());
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getEmail()).isEqualTo("user1@org-a.com");
    }
}
