package com.example.authenticationservice.region;

import com.example.authenticationservice.global.entity.BaseEntity;
import com.example.authenticationservice.subregion.SubRegion;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.SQLRestriction;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "regions")
@SQLRestriction("is_deleted = false")
public class Region extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(nullable = false)
    String name;

    @OneToMany(mappedBy = "region", fetch = FetchType.LAZY)
    List<SubRegion> subRegionList;

    @Builder.Default
    Boolean isDeleted = false;
}
