package com.example.studentcourse.dto.student;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentStatusUpdateDto {

    @NotNull(message = "active is required")
    private Boolean active;
}
