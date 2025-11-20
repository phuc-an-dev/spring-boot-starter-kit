package com.example.authenticationservice.service;

import com.example.authenticationservice.constant.RoleConstants;
import com.example.authenticationservice.entity.Permission;
import com.example.authenticationservice.entity.Role;
import com.example.authenticationservice.entity.User;
import com.example.authenticationservice.exception.EntityNotFoundException;
import com.example.authenticationservice.repository.RoleRepository;
import com.example.authenticationservice.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InitDataService {
    static final String ADMIN_EMAIL = "admin@gmail.com";
    static final String ADMIN_PASSWORD = "admin";
    UserRepository userRepository;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;

    public void init() {
        if (userRepository.findByEmail(ADMIN_EMAIL).isPresent()) {
            return;
        }
        // Save admin role
        Role adminRole = roleRepository.findById(RoleConstants.ROLE_ADMIN).orElseThrow(() -> new EntityNotFoundException("Role admin not found"));
        // Save admin user
        userRepository.save(User.builder()
                .email(ADMIN_EMAIL)
                .roles(Set.of(adminRole))
                .isVerified(true)
                .organizationId("1")
                .password(passwordEncoder.encode(ADMIN_PASSWORD))
                .build()
        );
    }

}
