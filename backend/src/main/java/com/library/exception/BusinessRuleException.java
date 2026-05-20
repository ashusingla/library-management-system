package com.library.exception;

/**
 * Thrown when a business rule is violated:
 *  - issuing a book with 0 available copies
 *  - issuing the same book twice to the same member without return
 *  - returning an already-returned transaction
 *  - issuing to an inactive member, etc.
 *
 * Mapped to HTTP 422 (Unprocessable Entity) by the global exception handler —
 * the request was structurally valid but violates domain rules.
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
