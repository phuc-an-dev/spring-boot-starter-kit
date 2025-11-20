package com.example.authenticationservice.repository;

import com.example.authenticationservice.entity.UserVerification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserVerificationRepository extends JpaRepository<UserVerification, String> {
}
