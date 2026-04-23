package com.example.authenticationservice.user;

import com.example.authenticationservice.global.entity.BaseEntity;
import com.example.authenticationservice.global.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.SQLRestriction;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(
        name = "users",
        indexes = {@Index(name = "idx_users_created_at", columnList = "created_at")})
@SQLRestriction("is_deleted = false")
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
