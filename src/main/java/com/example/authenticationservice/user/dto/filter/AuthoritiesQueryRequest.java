package com.example.authenticationservice.user.dto.filter;

import com.example.authenticationservice.global.utils.SpecificationUtils;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public class AuthoritiesQueryRequest<T> extends BaseQueryRequest<T> {
    String name;
    String description;

    @Override
    public Specification<T> build() {
        return Specification.allOf(buildCommonSpecifications());
    }

    List<Specification<T>> buildCommonSpecifications() {
        List<Specification<T>> specs = new ArrayList<>();
        if (StringUtils.hasText(this.name)) {
            specs.add(SpecificationUtils.likeIgnoreCase("name", this.name));
        }
        if (StringUtils.hasText(this.description)) {
            specs.add(SpecificationUtils.likeIgnoreCase("description", this.description));
        }
        return specs;
    }
}
