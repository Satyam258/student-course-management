package com.example.studentcourse.controller;

import com.example.studentcourse.dto.course.CourseRequestDto;
import com.example.studentcourse.dto.course.CourseResponseDto;
import com.example.studentcourse.dto.course.CourseStatusUpdateDto;
import com.example.studentcourse.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    public ResponseEntity<CourseResponseDto> createCourse(@Valid @RequestBody CourseRequestDto requestDto) {
        CourseResponseDto created = courseService.createCourse(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<CourseResponseDto> getAllCourses() {
        return courseService.getAllCourses();
    }

    @GetMapping("/{id}")
    public CourseResponseDto getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id);
    }

    @PutMapping("/{id}")
    public CourseResponseDto updateCourse(@PathVariable Long id,
                                           @Valid @RequestBody CourseRequestDto requestDto) {
        return courseService.updateCourse(id, requestDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public CourseResponseDto updateCourseStatus(@PathVariable Long id,
                                                  @Valid @RequestBody CourseStatusUpdateDto statusUpdateDto) {
        return courseService.setCourseActiveStatus(id, statusUpdateDto.getActive());
    }

    @GetMapping("/active")
    public List<CourseResponseDto> getActiveCourses() {
        return courseService.getActiveCourses();
    }

    @GetMapping("/available")
    public List<CourseResponseDto> getCoursesWithAvailableCapacity() {
        return courseService.getCoursesWithAvailableCapacity();
    }
}
