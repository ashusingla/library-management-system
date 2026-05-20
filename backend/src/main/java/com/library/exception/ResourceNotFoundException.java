package com.library.exception;

/**
 * Thrown when a requested resource (book, member, transaction) cannot be found.
 * Mapped to HTTP 404 by the global exception handler.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException of(String resource, Object id) {
        return new ResourceNotFoundException("%s with id '%s' not found".formatted(resource, id));
    }
}
