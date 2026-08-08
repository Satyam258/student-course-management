package com.example.studentcourse.controller;

import com.example.studentcourse.dto.enrollment.EnrollmentRequestDto;
import com.example.studentcourse.dto.enrollment.EnrollmentResponseDto;
import com.example.studentcourse.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/api/enrollments")
    public ResponseEntity<EnrollmentResponseDto> createEnrollment(
            @Valid @RequestBody EnrollmentRequestDto requestDto) {
        EnrollmentResponseDto created = enrollmentService.createEnrollment(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/api/enrollments")
    public List<EnrollmentResponseDto> getAllEnrollments() {
        return enrollmentService.getAllEnrollments();
    }

    @GetMapping("/api/enrollments/{id}")
    public EnrollmentResponseDto getEnrollmentById(@PathVariable Long id) {
        return enrollmentService.getEnrollmentById(id);
    }

    @PatchMapping("/api/enrollments/{id}/cancel")
    public EnrollmentResponseDto cancelEnrollment(@PathVariable Long id) {
        return enrollmentService.cancelEnrollment(id);
    }

    @PatchMapping("/api/enrollments/{id}/complete")
    public EnrollmentResponseDto completeEnrollment(@PathVariable Long id) {
        return enrollmentService.completeEnrollment(id);
    }

    @DeleteMapping("/api/enrollments/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.noContent().build();
    }

    // ---- nested read endpoints ----

    @GetMapping("/api/students/{studentId}/enrollments")
    public List<EnrollmentResponseDto> getEnrollmentsByStudent(@PathVariable Long studentId) {
        return enrollmentService.getEnrollmentsByStudent(studentId);
    }

    @GetMapping("/api/courses/{courseId}/enrollments")
    public List<EnrollmentResponseDto> getEnrollmentsByCourse(@PathVariable Long courseId) {
        return enrollmentService.getEnrollmentsByCourse(courseId);
    }

    @GetMapping("/api/courses/{courseId}/enrollments/active")
    public List<EnrollmentResponseDto> getActiveEnrollmentsByCourse(@PathVariable Long courseId) {
        return enrollmentService.getActiveEnrollmentsByCourse(courseId);
    }
}
