package com.example.studentcourse.dto.course;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponseDto {
    private Long id;
    private String name;
    private String code;
    private String description;
    private Integer credits;
    private Integer capacity;
    private Boolean active;
    private LocalDateTime createdAt;

    /** Number of currently ACTIVE enrollments - handy for clients, computed by the service. */
    private Long enrolledCount;
}
