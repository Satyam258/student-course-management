package com.example.studentcourse.service;

import com.example.studentcourse.dto.enrollment.EnrollmentRequestDto;
import com.example.studentcourse.dto.enrollment.EnrollmentResponseDto;

import java.util.List;

public interface EnrollmentService {

    EnrollmentResponseDto createEnrollment(EnrollmentRequestDto requestDto);

    EnrollmentResponseDto getEnrollmentById(Long id);

    List<EnrollmentResponseDto> getAllEnrollments();

    List<EnrollmentResponseDto> getEnrollmentsByStudent(Long studentId);

    List<EnrollmentResponseDto> getEnrollmentsByCourse(Long courseId);

    List<EnrollmentResponseDto> getActiveEnrollmentsByCourse(Long courseId);

    EnrollmentResponseDto cancelEnrollment(Long id);

    EnrollmentResponseDto completeEnrollment(Long id);

    void deleteEnrollment(Long id);
}
