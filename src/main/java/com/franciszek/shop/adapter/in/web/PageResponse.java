package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.application.port.Page;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    static <D, T> PageResponse<T> fromDomain(Page<D> page, Function<D, T> mapper) {
        Page<T> mapped = page.map(mapper);
        return new PageResponse<>(
                mapped.content(), mapped.page(), mapped.size(), mapped.totalElements(), mapped.totalPages());
    }
}
