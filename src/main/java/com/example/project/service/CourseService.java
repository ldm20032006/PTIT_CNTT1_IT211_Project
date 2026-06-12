package com.example.project.service;

import com.example.project.dto.request.CourseRequest;
import com.example.project.dto.request.CourseUpdateRequest;
import com.example.project.dto.response.CourseResponse;
import com.example.project.entity.Course;
import com.example.project.entity.Role;
import com.example.project.entity.User;
import com.example.project.repository.CourseRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseResponse create(CourseRequest request) {
        User lecturer = userRepository.findById(request.getLecturerId())
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        if (lecturer.getRole() != Role.LECTURER && lecturer.getRole() != Role.ADMIN) {
            throw new RuntimeException("Course owner must be lecturer or admin");
        }

        Course course = Course.builder()
                .courseName(request.getCourseName())
                .description(request.getDescription())
                .lecturer(lecturer)
                .build();

        courseRepository.save(course);
        return CourseResponse.from(course);
    }

    public CourseResponse update(Long id, CourseUpdateRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (request.getCourseName() != null) {
            course.setCourseName(request.getCourseName());
        }
        if (request.getDescription() != null) {
            course.setDescription(request.getDescription());
        }
        if (request.getLecturerId() != null) {
            User lecturer = userRepository.findById(request.getLecturerId())
                    .orElseThrow(() -> new RuntimeException("Lecturer not found"));
            if (lecturer.getRole() != Role.LECTURER && lecturer.getRole() != Role.ADMIN) {
                throw new RuntimeException("Course owner must be lecturer or admin");
            }
            course.setLecturer(lecturer);
        }

        courseRepository.save(course);
        return CourseResponse.from(course);
    }

    public void delete(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new RuntimeException("Course not found");
        }
        courseRepository.deleteById(id);
    }

    public Page<CourseResponse> getAll(int page, int size) {
        return courseRepository.findAll(PageRequest.of(page, size))
                .map(CourseResponse::from);
    }

    public Page<CourseResponse> search(String keyword, int page, int size) {
        return courseRepository.findByCourseNameContainingIgnoreCase(keyword, PageRequest.of(page, size))
                .map(CourseResponse::from);
    }
}
