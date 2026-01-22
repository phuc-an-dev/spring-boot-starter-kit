package com.example.authenticationservice.entity;

import com.example.authenticationservice.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "users")
public class User extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    String organizationId;
    @Column(unique = true)
    String email;
    String password;
    @Builder.Default
    Boolean isVerified = false;
    @Builder.Default
    Boolean isDeleted = false;
    @Enumerated(EnumType.STRING)
    @Builder.Default
    Role role = Role.USER;
}
