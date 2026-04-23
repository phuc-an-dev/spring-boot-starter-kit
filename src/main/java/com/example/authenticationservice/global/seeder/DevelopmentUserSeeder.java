package com.example.authenticationservice.global.seeder;

import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.global.properties.AdminProperties;
import com.example.authenticationservice.global.properties.SeederProperties;
import com.example.authenticationservice.user.User;
import com.example.authenticationservice.user.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class DevelopmentUserSeeder implements ApplicationRunner {
    AdminProperties adminProperties;
    SeederProperties seederProperties;
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        seedAdminUser();
        seedManagerUser();
        seedRegularUser();
        log.info("Development users seeding completed");
    }

    private void seedAdminUser() {
        String email = adminProperties.getEmail();
        if (userRepository.existsByEmail(email)) {
            log.info("Admin user already exists: {}", email);
            return;
        }
        User adminUser =
                User.builder()
                        .organizationId(adminProperties.getOrganizationId())
                        .email(email)
                        .password(passwordEncoder.encode(adminProperties.getPassword()))
                        .role(Role.ADMIN)
                        .isVerified(true)
                        .build();
        userRepository.save(adminUser);
        log.info("Admin user seeded: {}", email);
    }

    private void seedManagerUser() {
        String email = "manager@gmail.com";
        if (userRepository.existsByEmail(email)) {
            log.info("Manager user already exists: {}", email);
            return;
        }
        User managerUser =
                User.builder()
                        .organizationId("2")
                        .email(email)
                        .password(
                                passwordEncoder.encode(seederProperties.getManager().getPassword()))
                        .role(Role.MANAGER)
                        .isVerified(true)
                        .build();
        userRepository.save(managerUser);
        log.info("Manager user seeded: {}", email);
    }

    private void seedRegularUser() {
        String email = "user@gmail.com";
        if (userRepository.existsByEmail(email)) {
            log.info("Regular user already exists: {}", email);
            return;
        }
        User user =
                User.builder()
                        .organizationId("2")
                        .email(email)
                        .password(passwordEncoder.encode(seederProperties.getUser().getPassword()))
                        .role(Role.USER)
                        .isVerified(true)
                        .build();
        userRepository.save(user);
        log.info("Regular user seeded: {}", email);
    }
}
