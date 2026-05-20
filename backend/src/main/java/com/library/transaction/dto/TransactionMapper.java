package com.library.transaction.dto;

import com.library.transaction.Transaction;
import com.library.transaction.TransactionStatus;

import java.time.LocalDate;

public final class TransactionMapper {

    private TransactionMapper() {}

    /**
     * Builds a response, projecting OVERDUE if the loan is still active but
     * past due. Computed at read time (not stored) so it's always accurate
     * without needing a scheduled job to flip statuses.
     */
    public static TransactionResponse toResponse(Transaction tx) {
        TransactionStatus effectiveStatus = tx.getStatus();
        if (effectiveStatus == TransactionStatus.ISSUED
                && tx.getDueDate() != null
                && tx.getDueDate().isBefore(LocalDate.now())) {
            effectiveStatus = TransactionStatus.OVERDUE;
        }

        return TransactionResponse.builder()
                .id(tx.getId())
                .bookId(tx.getBook().getId())
                .bookTitle(tx.getBook().getTitle())
                .bookIsbn(tx.getBook().getIsbn())
                .memberId(tx.getMember().getId())
                .memberName(tx.getMember().getName())
                .memberEmail(tx.getMember().getEmail())
                .issuedAt(tx.getIssuedAt())
                .dueDate(tx.getDueDate())
                .returnedAt(tx.getReturnedAt())
                .status(effectiveStatus)
                .build();
    }
}
