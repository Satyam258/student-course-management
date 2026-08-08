package com.example.studentcourse.exception;

/**
 * Thrown when trying to create/update a resource in a way that violates
 * a uniqueness rule (e.g. duplicate student email, duplicate course code).
 * Mapped to HTTP 409 by GlobalExceptionHandler.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
