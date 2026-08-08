package com.example.studentcourse.service.impl;

import com.example.studentcourse.dto.student.StudentRequestDto;
import com.example.studentcourse.dto.student.StudentResponseDto;
import com.example.studentcourse.entity.Student;
import com.example.studentcourse.exception.BusinessRuleViolationException;
import com.example.studentcourse.exception.DuplicateResourceException;
import com.example.studentcourse.exception.ResourceNotFoundException;
import com.example.studentcourse.repository.EnrollmentRepository;
import com.example.studentcourse.repository.StudentRepository;
import com.example.studentcourse.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    public StudentResponseDto createStudent(StudentRequestDto requestDto) {
        if (studentRepository.existsByEmail(requestDto.getEmail())) {
            throw new DuplicateResourceException(
                    "A student with email '" + requestDto.getEmail() + "' already exists");
        }

        Student student = Student.builder()
                .name(requestDto.getName())
                .email(requestDto.getEmail())
                .age(requestDto.getAge())
                .department(requestDto.getDepartment())
                .active(true)
                .build();

        Student saved = studentRepository.save(student);
        return toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDto getStudentById(Long id) {
        return toResponseDto(findStudentOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponseDto> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public StudentResponseDto updateStudent(Long id, StudentRequestDto requestDto) {
        Student student = findStudentOrThrow(id);

        // Only re-check uniqueness if the email is actually changing.
        boolean emailChanged = !student.getEmail().equalsIgnoreCase(requestDto.getEmail());
        if (emailChanged && studentRepository.existsByEmail(requestDto.getEmail())) {
            throw new DuplicateResourceException(
                    "A student with email '" + requestDto.getEmail() + "' already exists");
        }

        student.setName(requestDto.getName());
        student.setEmail(requestDto.getEmail());
        student.setAge(requestDto.getAge());
        student.setDepartment(requestDto.getDepartment());

        Student updated = studentRepository.save(student);
        return toResponseDto(updated);
    }

    @Override
    public void deleteStudent(Long id) {
        Student student = findStudentOrThrow(id);

        // Referential-integrity as a business concern, not just a DB constraint:
        // we keep enrollment history intact rather than silently cascading deletes.
        if (enrollmentRepository.existsByStudentId(id)) {
            throw new BusinessRuleViolationException(
                    "Cannot delete student with id " + id +
                            " because enrollment history exists. Deactivate the student instead.");
        }

        studentRepository.delete(student);
    }

    @Override
    public StudentResponseDto setStudentActiveStatus(Long id, boolean active) {
        Student student = findStudentOrThrow(id);
        student.setActive(active);
        Student updated = studentRepository.save(student);
        return toResponseDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponseDto> getActiveStudents() {
        return studentRepository.findByActiveTrue().stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponseDto> getStudentsByDepartment(String department) {
        return studentRepository.findByDepartment(department).stream()
                .map(this::toResponseDto)
                .toList();
    }

    // ---- helpers ----

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Student", id));
    }

    private StudentResponseDto toResponseDto(Student student) {
        return StudentResponseDto.builder()
                .id(student.getId())
                .name(student.getName())
                .email(student.getEmail())
                .age(student.getAge())
                .department(student.getDepartment())
                .active(student.getActive())
                .createdAt(student.getCreatedAt())
                .build();
    }
}
