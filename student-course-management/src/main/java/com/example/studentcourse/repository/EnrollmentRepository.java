package com.example.studentcourse.repository;

import com.example.studentcourse.entity.Enrollment;
import com.example.studentcourse.entity.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // ---- fetch-joined reads: avoid N+1 when the caller needs student/course fields ----

    @Query("SELECT e FROM Enrollment e JOIN FETCH e.student JOIN FETCH e.course")
    List<Enrollment> findAllWithStudentAndCourse();

    @Query("SELECT e FROM Enrollment e JOIN FETCH e.student JOIN FETCH e.course WHERE e.student.id = :studentId")
    List<Enrollment> findByStudentIdWithCourse(@Param("studentId") Long studentId);

    @Query("SELECT e FROM Enrollment e JOIN FETCH e.student JOIN FETCH e.course WHERE e.course.id = :courseId")
    List<Enrollment> findByCourseIdWithStudent(@Param("courseId") Long courseId);

    /**
     * Active enrollments for a course, with student data pre-loaded.
     *
     * A plain derived method (findByCourseIdAndStatus) would work
     * functionally, but Spring Data's derived-query syntax has no way to
     * express "and also JOIN FETCH the related student" - fetch joins are
     * only available via @Query (or @EntityGraph). Since every caller of
     * this method needs student names for a DTO, @Query is the correct
     * choice here, not just a stylistic one.
     */
    @Query("SELECT e FROM Enrollment e JOIN FETCH e.student WHERE e.course.id = :courseId AND e.status = :status")
    List<Enrollment> findByCourseIdAndStatusWithStudent(@Param("courseId") Long courseId,
                                                          @Param("status") EnrollmentStatus status);

    // ---- existence/count checks: intentionally NOT fetch-joined, they never touch student/course fields ----

    /**
     * Does this student already have an ACTIVE enrollment in this course?
     * A three-column equality check maps cleanly to a derived method name;
     * returning boolean (not the entity) lets Hibernate generate an EXISTS
     * query instead of loading rows. EnrollmentServiceImpl uses this before
     * creating a new enrollment to enforce "no duplicate active enrollment."
     */
    boolean existsByStudentIdAndCourseIdAndStatus(Long studentId, Long courseId, EnrollmentStatus status);

    /**
     * How many ACTIVE enrollments does this course currently have?
     * Used by EnrollmentServiceImpl to enforce the capacity rule
     * (activeCount >= course.capacity -> reject) without loading any
     * Enrollment rows into memory - the database does the counting.
     */
    long countByCourseIdAndStatus(Long courseId, EnrollmentStatus status);

    /** How many ACTIVE enrollments does this student currently have (across all courses)? */
    long countByStudentIdAndStatus(Long studentId, EnrollmentStatus status);

    /**
     * Does this student have ANY enrollment history at all (any status)?
     * Used as a delete-guard in StudentServiceImpl - a student with
     * enrollment history should be deactivated, not deleted.
     */
    boolean existsByStudentId(Long studentId);

    /** Same delete-guard idea, applied to Course in CourseServiceImpl. */
    boolean existsByCourseId(Long courseId);

    // ---- bulk count for Course list view (see CourseServiceImpl) ----

    @Query("SELECT e.course.id AS courseId, COUNT(e) AS activeCount " +
           "FROM Enrollment e WHERE e.course.id IN :courseIds AND e.status = :status " +
           "GROUP BY e.course.id")
    List<CourseActiveCount> countActiveEnrollmentsGroupedByCourse(
            @Param("courseIds") List<Long> courseIds, @Param("status") EnrollmentStatus status);

    /** Small projection interface used by the bulk-count query above. */
    interface CourseActiveCount {
        Long getCourseId();
        Long getActiveCount();
    }
}
