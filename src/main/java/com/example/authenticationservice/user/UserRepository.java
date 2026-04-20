package com.example.authenticationservice.user;

import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    @Override
    @NonNull
    @EntityGraph(value = "User.roles.permissions", type = EntityGraph.EntityGraphType.FETCH)
    List<User> findAll();

    @Override
    @NonNull
    @EntityGraph(value = "User.roles.permissions", type = EntityGraph.EntityGraphType.FETCH)
    Page<User> findAll(@NonNull Pageable pageable);

    @Override
    @NonNull
    @EntityGraph(value = "User.roles.permissions", type = EntityGraph.EntityGraphType.FETCH)
    Optional<User> findById(@NonNull String id);

    @EntityGraph(value = "User.roles.permissions", type = EntityGraph.EntityGraphType.FETCH)
    Optional<User> findByEmail(String username);

    Boolean existsByEmail(String email);
}
