package com.library.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Used by issue() to enforce "a member cannot issue the same book twice
     * without returning it first". The composite index on
     * (member_id, book_id, status) makes this cheap.
     */
    Optional<Transaction> findFirstByMemberIdAndBookIdAndStatus(
            Long memberId, Long bookId, TransactionStatus status);

    Page<Transaction> findByMemberIdOrderByIssuedAtDesc(Long memberId, Pageable pageable);

    Page<Transaction> findByBookIdOrderByIssuedAtDesc(Long bookId, Pageable pageable);

    Page<Transaction> findAllByOrderByIssuedAtDesc(Pageable pageable);
}
