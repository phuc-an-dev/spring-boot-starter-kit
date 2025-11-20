package com.example.authenticationservice.dto.request.filter;

import com.example.authenticationservice.entity.Permission;
import com.example.authenticationservice.entity.Role;
import jakarta.persistence.criteria.SetJoin;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleQueryRequest extends AuthoritiesQueryRequest<Role> {
    List<Permission> permissions;

    @Override
    public Specification<Role> build() {
        List<Specification<Role>> specs = buildCommonSpecifications();
        if (!CollectionUtils.isEmpty(this.permissions)) {
            specs.add((root, query, cb) -> {
                SetJoin<Role, Permission> join = root.joinSet("permissions");
                query.distinct(true);
                return join.get("name").in(this.permissions);
            });
        }
        return Specification.allOf(specs);
    }
}
