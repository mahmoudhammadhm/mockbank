package com.example.mockbank.common.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/** A small, stable JSON shape for paged results (instead of exposing Spring's Page class). */
public record PageResponse<T>(List<T> items, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
