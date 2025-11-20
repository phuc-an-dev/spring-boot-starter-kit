package com.example.authenticationservice.repository;

import com.example.authenticationservice.entity.Role;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, String>, JpaSpecificationExecutor<Role> {
    @Override
    @EntityGraph(value = "Role.permissions", type = EntityGraph.EntityGraphType.FETCH)
    @NonNull
    Page<Role> findAll(@NonNull Specification<Role> spec, @NonNull Pageable pageable);

    @Override
    @EntityGraph(value = "Role.permissions", type = EntityGraph.EntityGraphType.FETCH)
    @NonNull
    Optional<Role> findById(@NonNull String id);
}
