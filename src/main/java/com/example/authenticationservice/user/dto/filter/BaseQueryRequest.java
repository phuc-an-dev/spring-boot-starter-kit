package com.example.authenticationservice.user.dto.filter;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class BaseQueryRequest<T> {
    String page = "0";
    String pageSize = "10";
    String sort = "";
    String order = "";

    public abstract Specification<T> build();

    public Pageable getPageable() {
        return PageRequest.of(this.getPage(), this.getPageSize(), this.getSortObject());
    }

    int getPage() {
        try {
            return Integer.parseInt(this.page);
        } catch (Exception e) {
            return 0;
        }
    }

    int getPageSize() {
        try {
            return Integer.parseInt(this.pageSize);
        } catch (Exception e) {
            return 10;
        }
    }

    public Sort getSortObject() {
        if (!StringUtils.hasText(this.sort)) {
            return Sort.unsorted();
        }
        return "asc".equalsIgnoreCase(this.order) ? Sort.by(Sort.Order.asc(this.sort)) : Sort.by(Sort.Order.desc(this.sort));
    }
}
