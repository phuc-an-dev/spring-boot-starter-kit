package com.example.authenticationservice.global.utils;

import org.springframework.data.jpa.domain.Specification;

public class SpecificationUtils {
    public static <T> Specification<T> likeIgnoreCase(String field, String value) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get(field)), "%" + value.toLowerCase() + "%");
    }
}
