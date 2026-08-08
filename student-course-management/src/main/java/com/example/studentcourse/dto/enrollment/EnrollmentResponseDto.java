package com.example.studentcourse.dto.enrollment;

import com.example.studentcourse.entity.EnrollmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Flattened view of an Enrollment - includes just enough Student/Course
 * info for a client to render a useful screen, without nesting full
 * StudentResponseDto/CourseResponseDto objects (which would over-fetch
 * and risk circular-shaped JSON).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentResponseDto {
    private Long id;

    private Long studentId;
    private String studentName;

    private Long courseId;
    private String courseName;
    private String courseCode;

    private LocalDateTime enrollmentDate;
    private EnrollmentStatus status;
}
