package com.example.authenticationservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@NamedEntityGraph(
        name = "User.roles.permissions",
        attributeNodes = {
                @NamedAttributeNode(value = "roles", subgraph = "roles-subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "roles-subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("permissions")
                        }
                )
        }
)
public class User {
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
    @ManyToMany
    Set<Role> roles;
}
