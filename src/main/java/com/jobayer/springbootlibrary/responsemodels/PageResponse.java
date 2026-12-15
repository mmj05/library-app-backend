package com.jobayer.springbootlibrary.responsemodels;

import org.springframework.data.domain.Page;

import java.util.List;

/** Stable JSON shape for paginated controller responses (instead of serializing PageImpl). */
public record PageResponse<T>(List<T> content, PageMeta page) {

    public record PageMeta(long totalElements, int totalPages, int size, int number) {
    }

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                new PageMeta(page.getTotalElements(), page.getTotalPages(), page.getSize(), page.getNumber()));
    }
}
