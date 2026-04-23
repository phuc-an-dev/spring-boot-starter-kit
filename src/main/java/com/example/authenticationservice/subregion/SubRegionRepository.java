package com.example.authenticationservice.subregion;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SubRegionRepository
        extends JpaRepository<SubRegion, String>, JpaSpecificationExecutor<SubRegion> {
    @Override
    @EntityGraph(value = "SubRegion.detail")
    Optional<SubRegion> findById(String id);

    List<SubRegion> findByRegionIdIn(Collection<String> regionIdCollection);
}
