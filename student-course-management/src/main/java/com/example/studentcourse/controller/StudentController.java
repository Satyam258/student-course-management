package com.example.studentcourse.controller;

import com.example.studentcourse.dto.student.StudentRequestDto;
import com.example.studentcourse.dto.student.StudentResponseDto;
import com.example.studentcourse.dto.student.StudentStatusUpdateDto;
import com.example.studentcourse.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Thin controller: receive request -> validate -> delegate to service -> return response.
 * No business logic lives here.
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<StudentResponseDto> createStudent(@Valid @RequestBody StudentRequestDto requestDto) {
        StudentResponseDto created = studentService.createStudent(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<StudentResponseDto> getAllStudents() {
        return studentService.getAllStudents();
    }

    @GetMapping("/{id}")
    public StudentResponseDto getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    @PutMapping("/{id}")
    public StudentResponseDto updateStudent(@PathVariable Long id,
                                             @Valid @RequestBody StudentRequestDto requestDto) {
        return studentService.updateStudent(id, requestDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public StudentResponseDto updateStudentStatus(@PathVariable Long id,
                                                    @Valid @RequestBody StudentStatusUpdateDto statusUpdateDto) {
        return studentService.setStudentActiveStatus(id, statusUpdateDto.getActive());
    }

    @GetMapping("/active")
    public List<StudentResponseDto> getActiveStudents() {
        return studentService.getActiveStudents();
    }

    @GetMapping("/department/{department}")
    public List<StudentResponseDto> getStudentsByDepartment(@PathVariable String department) {
        return studentService.getStudentsByDepartment(department);
    }
}
