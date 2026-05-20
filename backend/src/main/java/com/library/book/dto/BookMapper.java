package com.library.book.dto;

import com.library.book.Book;

/**
 * Manual entity↔DTO mapping. We use a final class with static methods rather
 * than a Spring bean (mapping is pure, stateless) and rather than MapStruct
 * (extra build-time dep / processor) to keep the project lean.
 */
public final class BookMapper {

    private BookMapper() {}

    public static Book toEntity(BookRequest req) {
        return Book.builder()
                .title(req.getTitle().trim())
                .author(req.getAuthor().trim())
                .isbn(req.getIsbn().trim())
                .category(trimToNull(req.getCategory()))
                .totalCopies(req.getTotalCopies())
                .availableCopies(req.getAvailableCopies())
                .shelfLocation(trimToNull(req.getShelfLocation()))
                .build();
    }

    /** In-place update — used by service when editing an existing Book. */
    public static void updateEntity(Book book, BookRequest req) {
        book.setTitle(req.getTitle().trim());
        book.setAuthor(req.getAuthor().trim());
        book.setIsbn(req.getIsbn().trim());
        book.setCategory(trimToNull(req.getCategory()));
        book.setTotalCopies(req.getTotalCopies());
        book.setAvailableCopies(req.getAvailableCopies());
        book.setShelfLocation(trimToNull(req.getShelfLocation()));
    }

    public static BookResponse toResponse(Book b) {
        return BookResponse.builder()
                .id(b.getId())
                .title(b.getTitle())
                .author(b.getAuthor())
                .isbn(b.getIsbn())
                .category(b.getCategory())
                .totalCopies(b.getTotalCopies())
                .availableCopies(b.getAvailableCopies())
                .shelfLocation(b.getShelfLocation())
                .createdAt(b.getCreatedAt())
                .updatedAt(b.getUpdatedAt())
                .build();
    }

    private static String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
