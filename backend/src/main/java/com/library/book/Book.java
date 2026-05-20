package com.library.book;

import com.library.common.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(
        name = "books",
        indexes = {
                @Index(name = "idx_books_isbn", columnList = "isbn", unique = true),
                @Index(name = "idx_books_title", columnList = "title"),
                @Index(name = "idx_books_author", columnList = "author"),
                @Index(name = "idx_books_category", columnList = "category")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLRestriction("deleted = false") // every JPA query auto-filters out soft-deleted rows
public class Book extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 255)
    private String author;

    @Column(nullable = false, unique = true, length = 32)
    private String isbn;

    @Column(length = 128)
    private String category;

    @Column(name = "total_copies", nullable = false)
    private Integer totalCopies;

    @Column(name = "available_copies", nullable = false)
    private Integer availableCopies;

    @Column(name = "shelf_location", length = 64)
    private String shelfLocation;

    /** Soft delete flag. SQLRestriction above filters these from all reads. */
    @Column(nullable = false)
    @Builder.Default
    private boolean deleted = false;

    /**
     * Optimistic lock. Hibernate auto-increments on every update; concurrent
     * stock changes will fail-fast with OptimisticLockException, surfaced as
     * HTTP 409. Cheap insurance against race conditions on availableCopies.
     */
    @Version
    @Column(nullable = false)
    private Long version;

    // ---------- domain behaviour ----------

    /** Atomically decrement availableCopies for an issue. */
    public void decrementAvailable() {
        if (this.availableCopies <= 0) {
            // Defensive: service layer already checks, but never trust callers.
            throw new IllegalStateException("No available copies to issue");
        }
        this.availableCopies = this.availableCopies - 1;
    }

    /** Increment availableCopies for a return. */
    public void incrementAvailable() {
        if (this.availableCopies >= this.totalCopies) {
            throw new IllegalStateException("availableCopies cannot exceed totalCopies");
        }
        this.availableCopies = this.availableCopies + 1;
    }
}
