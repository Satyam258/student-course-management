package com.example.studentcourse.repository;

import com.example.studentcourse.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Pure data-access layer. No business rules here - every method just answers
 * a "find/check/count" question. Decisions about WHAT those answers mean
 * (e.g. "is this student allowed to enroll?") stay in the service layer.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Find a student by their unique email address.
     * A natural companion to existsByEmail below - useful whenever the
     * service needs the FULL student record for a given email, not just
     * a yes/no answer.
     */
    Optional<Student> findByEmail(String email);

    /**
     * Check whether a student with this email already exists.
     * Deliberately separate from findByEmail: existsByEmail compiles to a
     * SQL EXISTS/COUNT query and never loads a full Student entity, so it's
     * cheaper than "findByEmail(...).isPresent()" when only a yes/no answer
     * is needed (as StudentServiceImpl does for uniqueness checks).
     */
    boolean existsByEmail(String email);

    /**
     * All students currently eligible to enroll (active = true).
     * "active" is a plain boolean column, so Spring Data's property-based
     * naming (findByActiveTrue) maps directly to WHERE active = true
     * with zero custom SQL needed.
     */
    List<Student> findByActiveTrue();

    /**
     * All students in a given department, e.g. for a departmental roster.
     * Simple equality filter on a single column - a textbook case for a
     * derived query method; writing this as @Query would just be more code
     * for the exact same generated SQL.
     */
    List<Student> findByDepartment(String department);
}
