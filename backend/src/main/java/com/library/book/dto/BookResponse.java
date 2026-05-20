package com.library.book.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class BookResponse {
    private final Long id;
    private final String title;
    private final String author;
    private final String isbn;
    private final String category;
    private final Integer totalCopies;
    private final Integer availableCopies;
    private final String shelfLocation;
    private final Instant createdAt;
    private final Instant updatedAt;
}
