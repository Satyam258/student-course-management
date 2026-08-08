package com.example.studentcourse.service;

import com.example.studentcourse.dto.course.CourseRequestDto;
import com.example.studentcourse.dto.course.CourseResponseDto;

import java.util.List;

public interface CourseService {

    CourseResponseDto createCourse(CourseRequestDto requestDto);

    CourseResponseDto getCourseById(Long id);

    List<CourseResponseDto> getAllCourses();

    CourseResponseDto updateCourse(Long id, CourseRequestDto requestDto);

    void deleteCourse(Long id);

    CourseResponseDto setCourseActiveStatus(Long id, boolean active);

    List<CourseResponseDto> getActiveCourses();

    List<CourseResponseDto> getCoursesWithAvailableCapacity();
}
