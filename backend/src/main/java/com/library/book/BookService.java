package com.library.book;

import com.library.book.dto.BookMapper;
import com.library.book.dto.BookRequest;
import com.library.book.dto.BookResponse;
import com.library.common.PagedResponse;
import com.library.exception.BusinessRuleException;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    @Transactional
    public BookResponse create(BookRequest req) {
        validateCopies(req.getAvailableCopies(), req.getTotalCopies());

        if (bookRepository.existsByIsbn(req.getIsbn().trim())) {
            throw new DuplicateResourceException("A book with isbn '%s' already exists".formatted(req.getIsbn()));
        }

        Book saved = bookRepository.save(BookMapper.toEntity(req));
        log.info("Created book id={} isbn={}", saved.getId(), saved.getIsbn());
        return BookMapper.toResponse(saved);
    }

    @Transactional
    public BookResponse update(Long id, BookRequest req) {
        validateCopies(req.getAvailableCopies(), req.getTotalCopies());

        Book book = getOrThrow(id);

        // ISBN uniqueness check only if it actually changed
        if (!book.getIsbn().equals(req.getIsbn().trim())
                && bookRepository.existsByIsbn(req.getIsbn().trim())) {
            throw new DuplicateResourceException("A book with isbn '%s' already exists".formatted(req.getIsbn()));
        }

        // Don't let admin set availableCopies below currently-issued count.
        int currentlyIssued = book.getTotalCopies() - book.getAvailableCopies();
        if (req.getTotalCopies() < currentlyIssued) {
            throw new BusinessRuleException(
                    "totalCopies (%d) cannot be less than currently issued copies (%d)"
                            .formatted(req.getTotalCopies(), currentlyIssued));
        }

        BookMapper.updateEntity(book, req);
        log.info("Updated book id={}", id);
        return BookMapper.toResponse(book);
    }

    /**
     * Soft delete. Chosen over hard delete because:
     *  1. Transaction history references books — hard deletes would either
     *     break FK constraints or orphan historical records.
     *  2. Recovery from accidental deletion is trivial (flip the flag).
     *  3. Audit / reporting workflows still see the book existed.
     */
    @Transactional
    public void delete(Long id) {
        Book book = getOrThrow(id);

        int currentlyIssued = book.getTotalCopies() - book.getAvailableCopies();
        if (currentlyIssued > 0) {
            throw new BusinessRuleException(
                    "Cannot delete book — %d copies are currently issued".formatted(currentlyIssued));
        }

        book.setDeleted(true);
        log.info("Soft-deleted book id={}", id);
    }

    @Transactional(readOnly = true)
    public BookResponse getById(Long id) {
        return BookMapper.toResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PagedResponse<BookResponse> search(String q, Pageable pageable) {
        Page<BookResponse> page = bookRepository.search(q, pageable).map(BookMapper::toResponse);
        return PagedResponse.from(page);
    }

    // ---------- internal helpers ----------

    /**
     * Used by TransactionService — package-private so it stays out of the
     * public service contract but transaction logic can still atomically
     * fetch + mutate a Book.
     */
   public Book getOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Book", id));
    }

    private void validateCopies(int available, int total) {
        if (available > total) {
            throw new BusinessRuleException(
                    "availableCopies (%d) cannot exceed totalCopies (%d)".formatted(available, total));
        }
    }
}
