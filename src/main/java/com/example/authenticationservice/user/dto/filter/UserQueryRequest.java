package com.example.authenticationservice.user.dto.filter;

import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.user.User;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserQueryRequest extends BaseQueryRequest<User> {
    String query = "";
    String role = "";

    @Override
    public Specification<User> build() {
        return (root, cq, cb) -> {
            List<Predicate> predicateList = new ArrayList<>();
            if (StringUtils.hasText(this.organizationId)) {
                predicateList.add(cb.equal(root.get("organizationId"), this.organizationId));
            }
            if (StringUtils.hasText(this.query)) {
                String q = this.query.trim();
                if (q.length() >= 2) {
                    predicateList.add(
                            cb.like(cb.lower(root.get("email")), "%" + q.toLowerCase() + "%"));
                }
            }
            if (StringUtils.hasText(this.role)) {
                Role parsedRole = parseRole(this.role);
                if (parsedRole != null) {
                    predicateList.add(cb.equal(root.get("role"), parsedRole));
                }
            }
            Instant from = getFromInstant();
            Instant to = getToInstant();
            if (from != null)
                predicateList.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            if (to != null) predicateList.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            return cb.and(predicateList.toArray(new Predicate[0]));
        };
    }

    private Role parseRole(String value) {
        try {
            return Role.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
