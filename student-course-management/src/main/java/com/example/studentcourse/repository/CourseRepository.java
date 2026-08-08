package com.example.studentcourse.repository;

import com.example.studentcourse.entity.Course;
import com.example.studentcourse.entity.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    /** Find a course by its unique code, e.g. for lookups where the caller has a code, not an id. */
    Optional<Course> findByCode(String code);

    /**
     * Check whether a course code already exists.
     * Same reasoning as StudentRepository.existsByEmail: an EXISTS-style
     * query is cheaper than loading a full Course just to check presence.
     */
    boolean existsByCode(String code);

    /** All currently open courses (active = true), e.g. for a course catalog view. */
    List<Course> findByActiveTrue();

    /**
     * Active courses that still have at least one open seat.
     *
     * This CANNOT be a derived query method: "capacity minus the number of
     * currently ACTIVE enrollments" is an aggregate comparison across TWO
     * entities (Course and Enrollment), and Spring Data's method-name
     * parsing has no vocabulary for "count of a related entity, filtered
     * by status, compared against a column." A correlated subquery in JPQL
     * is the natural fit, so @Query is the right tool here - not a
     * shortcut, but the only clean option.
     */
    @Query("SELECT c FROM Course c WHERE c.active = true AND c.capacity > " +
           "(SELECT COUNT(e) FROM Enrollment e WHERE e.course = c AND e.status = :status)")
    List<Course> findActiveCoursesWithAvailableCapacity(@Param("status") EnrollmentStatus status);
}
