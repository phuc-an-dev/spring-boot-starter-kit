package com.example.authenticationservice.global.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PageResponse<T> {
    int page;
    int pageSize;
    int totalPages;
    int totalElements;
    int numberOfElements;
    boolean isFirst;
    boolean isLast;
    List<T> data;

    public PageResponse(Page<T> pageData) {
        this(pageData, pageData.getContent());
    }

    public PageResponse(Page<?> pageData, List<T> data) {
        Pageable pageable = pageData.getPageable();
        this.page = pageable.getPageNumber();
        this.pageSize = pageable.getPageSize();
        this.totalPages = pageData.getTotalPages();
        this.totalElements = (int) pageData.getTotalElements();
        this.numberOfElements = pageData.getNumberOfElements();
        this.isFirst = pageData.isFirst();
        this.isLast = pageData.isLast();
        this.data = data;
    }

    public static <T, R> PageResponse<R> from(Page<T> pageData, Function<? super T, ? extends R> mapper) {
        List<R> mappedData = pageData.getContent().stream().map(mapper).collect(Collectors.toList());
        return new PageResponse<>(pageData, mappedData);
    }
}
