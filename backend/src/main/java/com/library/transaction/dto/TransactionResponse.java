package com.library.transaction.dto;

import com.library.transaction.TransactionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
public class TransactionResponse {
    private final Long id;

    private final Long bookId;
    private final String bookTitle;
    private final String bookIsbn;

    private final Long memberId;
    private final String memberName;
    private final String memberEmail;

    private final Instant issuedAt;
    private final LocalDate dueDate;
    private final Instant returnedAt;

    /** Reflects derived OVERDUE state, not just the stored DB value. */
    private final TransactionStatus status;
}
