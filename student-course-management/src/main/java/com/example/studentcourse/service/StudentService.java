package com.example.studentcourse.service;

import com.example.studentcourse.dto.student.StudentRequestDto;
import com.example.studentcourse.dto.student.StudentResponseDto;

import java.util.List;

public interface StudentService {

    StudentResponseDto createStudent(StudentRequestDto requestDto);

    StudentResponseDto getStudentById(Long id);

    List<StudentResponseDto> getAllStudents();

    StudentResponseDto updateStudent(Long id, StudentRequestDto requestDto);

    void deleteStudent(Long id);

    StudentResponseDto setStudentActiveStatus(Long id, boolean active);

    List<StudentResponseDto> getActiveStudents();

    List<StudentResponseDto> getStudentsByDepartment(String department);
}
