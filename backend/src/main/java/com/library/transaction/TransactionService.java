package com.library.transaction;

import com.library.book.Book;
import com.library.book.BookService;
import com.library.common.PagedResponse;
import com.library.exception.BusinessRuleException;
import com.library.exception.ResourceNotFoundException;
import com.library.member.Member;
import com.library.member.MemberService;
import com.library.member.MemberStatus;
import com.library.transaction.dto.IssueRequest;
import com.library.transaction.dto.TransactionMapper;
import com.library.transaction.dto.TransactionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Core workflow service. Owns the rules for issue and return.
 *
 * Why this service depends on BookService / MemberService (not their repos):
 *  - keeps the "fetch or 404" logic in one place
 *  - lets those services evolve independently (e.g. add caching, soft-delete
 *    semantics, validation) without TransactionService having to know
 *  - the package-private getOrThrow() methods are the deliberate seam
 *
 * Why @Transactional at the class level:
 *  - issue() and returnBook() each touch two aggregates (book stock + new tx)
 *  - we need atomicity: stock decrement and tx insert must commit together
 *  - JPA optimistic locking on Book (the @Version field) catches concurrent
 *    issues — a duplicate decrement on the same stale book version will
 *    fail with HTTP 409, which the frontend can retry
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final BookService bookService;
    private final MemberService memberService;

    @Value("${library.loan.default-days:14}")
    private int defaultLoanDays;

    // ---------- write operations ----------

    public TransactionResponse issue(IssueRequest req) {
        Book book = bookService.getOrThrow(req.getBookId());
        Member member = memberService.getOrThrow(req.getMemberId());

        // Rule: only active members can issue
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessRuleException("Member is not active and cannot issue books");
        }

        // Rule: must have available copies
        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("No available copies for this book");
        }

        // Rule: a member cannot issue the same book twice without returning it
        transactionRepository
                .findFirstByMemberIdAndBookIdAndStatus(member.getId(), book.getId(), TransactionStatus.ISSUED)
                .ifPresent(existing -> {
                    throw new BusinessRuleException(
                            "Member already has an active loan for this book (transaction id %d)"
                                    .formatted(existing.getId()));
                });

        LocalDate dueDate = req.getDueDate() != null
                ? req.getDueDate()
                : LocalDate.now().plusDays(defaultLoanDays);

        // Atomic stock decrement on the managed entity → flushed with the tx insert
        book.decrementAvailable();

        Transaction tx = Transaction.builder()
                .book(book)
                .member(member)
                .issuedAt(Instant.now())
                .dueDate(dueDate)
                .status(TransactionStatus.ISSUED)
                .build();

        Transaction saved = transactionRepository.save(tx);
        log.info("Issued book id={} to member id={} (tx id={}, due {})",
                book.getId(), member.getId(), saved.getId(), dueDate);

        return TransactionMapper.toResponse(saved);
    }

    public TransactionResponse returnBook(Long transactionId) {
        Transaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> ResourceNotFoundException.of("Transaction", transactionId));

        // Rule: cannot return an already-returned transaction
        if (tx.getStatus() == TransactionStatus.RETURNED || tx.getReturnedAt() != null) {
            throw new BusinessRuleException("This transaction has already been returned");
        }

        // Rule: stock cannot exceed totalCopies (defensive — should be impossible
        // unless data is corrupted, but we'd rather fail loudly than silently
        // create phantom inventory).
        Book book = tx.getBook();
        book.incrementAvailable();

        tx.setReturnedAt(Instant.now());
        tx.setStatus(TransactionStatus.RETURNED);

        log.info("Returned tx id={} (book id={}, member id={})",
                tx.getId(), book.getId(), tx.getMember().getId());

        return TransactionMapper.toResponse(tx);
    }

    // ---------- read operations ----------

    @Transactional(readOnly = true)
    public TransactionResponse getById(Long id) {
        Transaction tx = transactionRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Transaction", id));
        return TransactionMapper.toResponse(tx);
    }

    @Transactional(readOnly = true)
    public PagedResponse<TransactionResponse> list(Long memberId, Long bookId, Pageable pageable) {
        Page<Transaction> page;
        if (memberId != null) {
            page = transactionRepository.findByMemberIdOrderByIssuedAtDesc(memberId, pageable);
        } else if (bookId != null) {
            page = transactionRepository.findByBookIdOrderByIssuedAtDesc(bookId, pageable);
        } else {
            page = transactionRepository.findAllByOrderByIssuedAtDesc(pageable);
        }
        return PagedResponse.from(page.map(TransactionMapper::toResponse));
    }
}
