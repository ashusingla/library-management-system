package com.library.transaction;

public enum TransactionStatus {
    /** Book is currently with the member and not yet overdue. */
    ISSUED,
    /** Book has been returned. */
    RETURNED,
    /**
     * Book is still with the member but past dueDate.
     * Note: derived/projected via TransactionService rather than stored,
     * so it's always accurate without a scheduled job. Stored value is
     * only used as a snapshot at write time.
     */
    OVERDUE
}
