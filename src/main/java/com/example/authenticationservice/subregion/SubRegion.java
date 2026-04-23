package com.example.authenticationservice.subregion;

import com.example.authenticationservice.global.entity.BaseEntity;
import com.example.authenticationservice.region.Region;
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
@Table(name = "sub_regions")
@SQLRestriction("is_deleted = false")
@NamedEntityGraph(
        name = "SubRegion.detail",
        attributeNodes = @NamedAttributeNode("region")
)
public class SubRegion extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    @Column(nullable = false)
    String name;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id", nullable = false)
    Region region;
    @Builder.Default
    Boolean isDeleted = false;
}