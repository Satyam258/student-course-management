package com.example.studentcourse.dto.course;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseStatusUpdateDto {

    @NotNull(message = "active is required")
    private Boolean active;
}
