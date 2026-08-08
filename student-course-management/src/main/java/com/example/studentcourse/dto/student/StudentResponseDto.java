package com.example.studentcourse.dto.student;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponseDto {
    private Long id;
    private String name;
    private String email;
    private Integer age;
    private String department;
    private Boolean active;
    private LocalDateTime createdAt;
}
