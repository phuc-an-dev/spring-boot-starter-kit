package com.example.authenticationservice.region.dto;

import com.example.authenticationservice.region.Region;
import com.example.authenticationservice.user.dto.filter.BaseQueryRequest;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RegionQueryRequest extends BaseQueryRequest<Region> {
    String name = "";
    Set<Include> includeSet = new HashSet<>();

    @Override
    public Specification<Region> build() {
        return (root, cq, cb) -> {
            List<Predicate> predicateList = new ArrayList<>();
            if (StringUtils.hasText(this.name)) {
                predicateList.add(
                        cb.like(cb.lower(root.get("name")), "%" + this.name.toLowerCase() + "%"));
            }
            Instant from = getFromInstant();
            Instant to = getToInstant();
            if (from != null) {
                predicateList.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }
            if (to != null) {
                predicateList.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            }
            return cb.and(predicateList.toArray(new Predicate[0]));
        };
    }

    public enum Include {
        SUB_REGIONS
    }
}
