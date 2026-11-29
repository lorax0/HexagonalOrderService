package com.franciszek.shop.application.port;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageTest {

    @ParameterizedTest
    @CsvSource({"-1, 10", "0, 0", "0, 101"})
    void rejectsInvalidQuery(int page, int size) {
        assertThatThrownBy(() -> new PageQuery(page, size)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void computesOffset() {
        assertThat(new PageQuery(3, 20).offset()).isEqualTo(60);
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "1, 1", "10, 1", "11, 2"})
    void computesTotalPages(long totalElements, int totalPages) {
        assertThat(new Page<>(List.of(), 0, 10, totalElements).totalPages()).isEqualTo(totalPages);
    }

    @Test
    void mapsContentAndKeepsPaging() {
        Page<String> page = new Page<>(List.of(1, 2), 1, 2, 5).map(String::valueOf);

        assertThat(page).isEqualTo(new Page<>(List.of("1", "2"), 1, 2, 5));
    }

    @ParameterizedTest
    @CsvSource({"0, 1", "0, 100"})
    void acceptsSizesOnTheBoundaries(int page, int size) {
        assertThat(new PageQuery(page, size).size()).isEqualTo(size);
    }
}
