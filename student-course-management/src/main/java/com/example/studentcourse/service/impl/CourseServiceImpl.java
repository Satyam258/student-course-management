package com.example.studentcourse.service.impl;

import com.example.studentcourse.dto.course.CourseRequestDto;
import com.example.studentcourse.dto.course.CourseResponseDto;
import com.example.studentcourse.entity.Course;
import com.example.studentcourse.entity.EnrollmentStatus;
import com.example.studentcourse.exception.BusinessRuleViolationException;
import com.example.studentcourse.exception.DuplicateResourceException;
import com.example.studentcourse.exception.ResourceNotFoundException;
import com.example.studentcourse.repository.CourseRepository;
import com.example.studentcourse.repository.EnrollmentRepository;
import com.example.studentcourse.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    public CourseResponseDto createCourse(CourseRequestDto requestDto) {
        if (courseRepository.existsByCode(requestDto.getCode())) {
            throw new DuplicateResourceException(
                    "A course with code '" + requestDto.getCode() + "' already exists");
        }

        Course course = Course.builder()
                .name(requestDto.getName())
                .code(requestDto.getCode())
                .description(requestDto.getDescription())
                .credits(requestDto.getCredits())
                .capacity(requestDto.getCapacity())
                .active(true)
                .build();

        Course saved = courseRepository.save(course);
        return toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponseDto getCourseById(Long id) {
        return toResponseDto(findCourseOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> getAllCourses() {
        return toResponseDtosBulk(courseRepository.findAll());
    }

    @Override
    public CourseResponseDto updateCourse(Long id, CourseRequestDto requestDto) {
        Course course = findCourseOrThrow(id);

        boolean codeChanged = !course.getCode().equalsIgnoreCase(requestDto.getCode());
        if (codeChanged && courseRepository.existsByCode(requestDto.getCode())) {
            throw new DuplicateResourceException(
                    "A course with code '" + requestDto.getCode() + "' already exists");
        }

        // Guard against shrinking capacity below the number of students already active.
        long activeCount = enrollmentRepository.countByCourseIdAndStatus(id, EnrollmentStatus.ACTIVE);
        if (requestDto.getCapacity() < activeCount) {
            throw new BusinessRuleViolationException(
                    "Cannot set capacity to " + requestDto.getCapacity() +
                            " because there are already " + activeCount + " active enrollments");
        }

        course.setName(requestDto.getName());
        course.setCode(requestDto.getCode());
        course.setDescription(requestDto.getDescription());
        course.setCredits(requestDto.getCredits());
        course.setCapacity(requestDto.getCapacity());

        Course updated = courseRepository.save(course);
        return toResponseDto(updated);
    }

    @Override
    public void deleteCourse(Long id) {
        Course course = findCourseOrThrow(id);

        if (enrollmentRepository.existsByCourseId(id)) {
            throw new BusinessRuleViolationException(
                    "Cannot delete course with id " + id +
                            " because enrollment history exists. Deactivate the course instead.");
        }

        courseRepository.delete(course);
    }

    @Override
    public CourseResponseDto setCourseActiveStatus(Long id, boolean active) {
        Course course = findCourseOrThrow(id);
        course.setActive(active);
        Course updated = courseRepository.save(course);
        return toResponseDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> getActiveCourses() {
        return toResponseDtosBulk(courseRepository.findByActiveTrue());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> getCoursesWithAvailableCapacity() {
        return toResponseDtosBulk(courseRepository.findActiveCoursesWithAvailableCapacity(EnrollmentStatus.ACTIVE));
    }

    // ---- helpers ----

    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forEntity("Course", id));
    }

    /**
     * Shared mapping path for every method that returns a LIST of courses.
     * Fetches all active-enrollment counts in a single grouped query instead
     * of one query per course, so every list endpoint - not just
     * getAllCourses() - avoids the N+1 pattern.
     */
    private List<CourseResponseDto> toResponseDtosBulk(List<Course> courses) {
        List<Long> courseIds = courses.stream().map(Course::getId).toList();
        Map<Long, Long> activeCountsByCourseId = new HashMap<>();
        if (!courseIds.isEmpty()) {
            enrollmentRepository.countActiveEnrollmentsGroupedByCourse(courseIds, EnrollmentStatus.ACTIVE)
                    .forEach(row -> activeCountsByCourseId.put(row.getCourseId(), row.getActiveCount()));
        }
        return courses.stream()
                .map(course -> toResponseDto(course, activeCountsByCourseId.getOrDefault(course.getId(), 0L)))
                .toList();
    }

    /** Used for single-course reads (create/get/update/status-change) - one query is fine here. */
    private CourseResponseDto toResponseDto(Course course) {
        long enrolledCount = enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.ACTIVE);
        return toResponseDto(course, enrolledCount);
    }

    /** Shared field-mapping - both single-read and bulk-list paths funnel through here. */
    private CourseResponseDto toResponseDto(Course course, long enrolledCount) {
        return CourseResponseDto.builder()
                .id(course.getId())
                .name(course.getName())
                .code(course.getCode())
                .description(course.getDescription())
                .credits(course.getCredits())
                .capacity(course.getCapacity())
                .active(course.getActive())
                .createdAt(course.getCreatedAt())
                .enrolledCount(enrolledCount)
                .build();
    }
}
