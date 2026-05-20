package com.library.exception;

/**
 * Thrown when a unique-constraint-violating value is supplied
 * (e.g. duplicate ISBN, duplicate member email).
 * Mapped to HTTP 409 by the global exception handler.
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
