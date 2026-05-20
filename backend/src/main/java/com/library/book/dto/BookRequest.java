package com.library.book.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Inbound payload for create/update. Kept separate from the entity so that:
 *  - the entity can evolve without breaking the public API
 *  - request-only validation lives here, not on the JPA model
 *  - we never accidentally bind/expose internal fields (deleted, version)
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookRequest {

    @NotBlank(message = "title is required")
    @Size(max = 255)
    private String title;

    @NotBlank(message = "author is required")
    @Size(max = 255)
    private String author;

    @NotBlank(message = "isbn is required")
    @Size(max = 32)
    @Pattern(regexp = "^[0-9Xx\\-]+$", message = "isbn may contain only digits, dashes, or X")
    private String isbn;

    @Size(max = 128)
    private String category;

    @NotNull(message = "totalCopies is required")
    @Min(value = 0, message = "totalCopies must be >= 0")
    private Integer totalCopies;

    @NotNull(message = "availableCopies is required")
    @Min(value = 0, message = "availableCopies must be >= 0")
    private Integer availableCopies;

    @Size(max = 64)
    private String shelfLocation;
}
