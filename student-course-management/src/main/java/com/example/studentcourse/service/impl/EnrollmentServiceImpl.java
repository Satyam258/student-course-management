package com.example.studentcourse.service.impl;

import com.example.studentcourse.dto.enrollment.EnrollmentRequestDto;
import com.example.studentcourse.dto.enrollment.EnrollmentResponseDto;
import com.example.studentcourse.entity.Course;
import com.example.studentcourse.entity.Enrollment;
import com.example.studentcourse.entity.EnrollmentStatus;
import com.example.studentcourse.entity.Student;
import com.example.studentcourse.exception.BusinessRuleViolationException;
import com.example.studentcourse.exception.ResourceNotFoundException;
import com.example.studentcourse.repository.CourseRepository;
import com.example.studentcourse.repository.EnrollmentRepository;
import com.example.studentcourse.repository.StudentRepository;
import com.example.studentcourse.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Override
    public EnrollmentResponseDto createEnrollment(EnrollmentRequestDto requestDto) {
        Student student = studentRepository.findById(requestDto.getStudentId())
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Student", requestDto.getStudentId()));

        Course course = courseRepository.findById(requestDto.getCourseId())
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Course", requestDto.getCourseId()));

        // Rule: only active students can enroll.
        if (!Boolean.TRUE.equals(student.getActive())) {
            throw new BusinessRuleViolationException(
                    "Student with id " + student.getId() + " is not active and cannot enroll");
        }

        // Rule: only active courses can accept enrollments.
        if (!Boolean.TRUE.equals(course.getActive())) {
            throw new BusinessRuleViolationException(
                    "Course with id " + course.getId() + " is not active and cannot accept enrollments");
        }

        // Rule: a student cannot have more than one ACTIVE enrollment for the same course.
        boolean alreadyActivelyEnrolled = enrollmentRepository.existsByStudentIdAndCourseIdAndStatus(
                student.getId(), course.getId(), EnrollmentStatus.ACTIVE);
        if (alreadyActivelyEnrolled) {
            throw new BusinessRuleViolationException(
                    "Student with id " + student.getId() +
                            " already has an active enrollment in course id " + course.getId());
        }

        // Rule: course capacity cannot be exceeded. CANCELLED enrollments do not count.
        long activeEnrollmentCount = enrollmentRepository.countByCourseIdAndStatus(
                course.getId(), EnrollmentStatus.ACTIVE);
        if (activeEnrollmentCount >= course.getCapacity()) {
            throw new BusinessRuleViolationException(
                    "Course '" + course.getCode() + "' has reached its capacity of " + course.getCapacity());
        }

        // Rule: new enrollments always start as ACTIVE, regardless of what a client might send.
        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .enrollmentDate(LocalDateTime.now())
                .status(EnrollmentStatus.ACTIVE)
                .build();

        Enrollment saved = enrollmentRepository.save(enrollment);
        return toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EnrollmentResponseDto getEnrollmentById(Long id) {
        return toResponseDto(findEnrollmentOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDto> getAllEnrollments() {
        // Fetch-joined query: loads student + course in the SAME query instead of
        // triggering a lazy-load per row per relationship (avoids N+1).
        return enrollmentRepository.findAllWithStudentAndCourse().stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDto> getEnrollmentsByStudent(Long studentId) {
        // Fail fast with a clear 404 if the student doesn't exist, rather than
        // silently returning an empty list which would look like "no enrollments".
        if (!studentRepository.existsById(studentId)) {
            throw ResourceNotFoundException.forEntity("Student", studentId);
        }
        return enrollmentRepository.findByStudentIdWithCourse(studentId).stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDto> getEnrollmentsByCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw ResourceNotFoundException.forEntity("Course", courseId);
        }
        return enrollmentRepository.findByCourseIdWithStudent(courseId).stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDto> getActiveEnrollmentsByCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw ResourceNotFoundException.forEntity("Course", courseId);
        }
        return enrollmentRepository.findByCourseIdAndStatusWithStudent(courseId, EnrollmentStatus.ACTIVE).stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public EnrollmentResponseDto cancelEnrollment(Long id) {
        Enrollment enrollment = findEnrollmentOrThrow(id);

        // A cancelled/completed enrollment cannot be blindly overwritten - state
        // transitions are explicit business operations, not raw field updates.
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Only an ACTIVE enrollment can be cancelled. Current status: " + enrollment.getStatus());
        }

        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        Enrollment updated = enrollmentRepository.save(enrollment);
        return toResponseDto(updated);
    }

    @Override
    public EnrollmentResponseDto completeEnrollment(Long id) {
        Enrollment enrollment = findEnrollmentOrThrow(id);

        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Only an ACTIVE enrollment can be completed. Current status: " + enrollment.getStatus());
        }

        enrollment.setStatus(EnrollmentStatus.COMPLETED);
        Enrollment updated = enrollmentRepository.save(enrollment);
        return toResponseDto(updated);
    }

    @Override
    public void deleteEnrollment(Long id) {
        // Hard delete is intentionally available (e.g. for admin/data-cleanup use),
        // but note this is NOT how cancellation should normally happen - use
        // cancelEnrollment() for that so history is preserved.
        Enrollment enrollment = findEnrollmentOrThrow(id);
        enrollmentRepository.delete(enrollment);
    }

    // ---- helpers ----

    private Enrollment findEnrollmentOrThrow(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Enrollment", id));
    }

    private EnrollmentResponseDto toResponseDto(Enrollment enrollment) {
        return EnrollmentResponseDto.builder()
                .id(enrollment.getId())
                .studentId(enrollment.getStudent().getId())
                .studentName(enrollment.getStudent().getName())
                .courseId(enrollment.getCourse().getId())
                .courseName(enrollment.getCourse().getName())
                .courseCode(enrollment.getCourse().getCode())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .status(enrollment.getStatus())
                .build();
    }
}
