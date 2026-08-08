package com.example.studentcourse.entity;

/**
 * Represents the lifecycle state of an Enrollment.
 *
 * ACTIVE    - student is currently enrolled and counts toward course capacity.
 * COMPLETED - student finished the course; record is kept for history.
 * CANCELLED - enrollment was cancelled; does NOT count toward course capacity.
 */
public enum EnrollmentStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED
}
