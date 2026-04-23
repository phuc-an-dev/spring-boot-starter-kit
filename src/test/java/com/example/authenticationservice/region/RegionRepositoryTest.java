package com.example.authenticationservice.region;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@EnableJpaAuditing
@ActiveProfiles("test")
@DisplayName("RegionRepository Tests")
class RegionRepositoryTest {
    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private RegionRepository regionRepository;
    private Region testRegion;

    @BeforeEach
    void setUp() {
        regionRepository.deleteAll();
        testRegion = Region.builder()
                .name("South East Asia")
                .build();
        entityManager.persistAndFlush(testRegion);
        entityManager.clear();
    }

    @Nested
    @DisplayName("findById() Tests")
    class FindByIdTests {
        @Test
        @DisplayName("Should return region when ID exists")
        void givenExistingId_whenFindById_thenReturnRegion() {
            Optional<Region> result = regionRepository.findById(testRegion.getId());
            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo(testRegion.getName());
        }

        @Test
        @DisplayName("Should return empty when ID does not exist")
        void givenNonExistentId_whenFindById_thenReturnEmpty() {
            Optional<Region> result = regionRepository.findById("non-existent-id");
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Soft Delete Tests")
    class SoftDeleteTests {
        @Test
        @DisplayName("Should not return region when isDeleted is true")
        void givenDeletedRegion_whenFindById_thenReturnEmpty() {
            testRegion.setIsDeleted(true);
            regionRepository.save(testRegion);
            entityManager.flush();
            entityManager.clear();

            Optional<Region> result = regionRepository.findById(testRegion.getId());
            assertThat(result).isEmpty();
        }
    }
}
