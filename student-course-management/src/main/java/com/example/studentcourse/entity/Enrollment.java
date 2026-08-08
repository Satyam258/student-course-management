package com.example.studentcourse.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Explicit join entity between Student and Course.
 * We intentionally do NOT model Student<->Course as a raw @ManyToMany
 * because an enrollment carries its own attributes (date, status) and
 * its own lifecycle (active -> completed / cancelled).
 */
@Entity
@Table(name = "enrollments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "enrollment_date", nullable = false)
    private LocalDateTime enrollmentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EnrollmentStatus status;

    @PrePersist
    protected void onCreate() {
        if (this.enrollmentDate == null) {
            this.enrollmentDate = LocalDateTime.now();
        }
        // Deliberately NOT defaulting status here. "A new enrollment starts
        // ACTIVE" is a business rule and belongs solely to EnrollmentServiceImpl.
        // If this entity is ever persisted without going through the service,
        // it should fail loudly (status is NOT NULL) rather than silently guess.
    }
}
