package com.example.studentcourse.exception;

/**
 * Thrown when a request is well-formed but violates a domain/business rule,
 * e.g. enrolling an inactive student, exceeding course capacity, or
 * attempting an invalid enrollment status transition.
 * Mapped to HTTP 400 by GlobalExceptionHandler.
 */
public class BusinessRuleViolationException extends RuntimeException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
