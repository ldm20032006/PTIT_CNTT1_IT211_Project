package com.example.project.service;

import com.example.project.dto.request.AssignmentRequest;
import com.example.project.dto.response.AssignmentResponse;
import com.example.project.entity.Assignment;
import com.example.project.entity.Role;
import com.example.project.entity.User;
import com.example.project.repository.AssignmentRepository;
import com.example.project.repository.CourseRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public AssignmentResponse create(AssignmentRequest request) {
        if (request.getCourseId() == null || request.getLecturerId() == null) {
            throw new RuntimeException("Course and lecturer are required");
        }
        User lecturer = userRepository.findById(request.getLecturerId())
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        if (lecturer.getRole() != Role.LECTURER && lecturer.getRole() != Role.ADMIN) {
            throw new RuntimeException("Assignment owner must be lecturer or admin");
        }

        Assignment assignment = Assignment.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .deadline(request.getDeadline())
                .createdAt(LocalDateTime.now())
                .course(courseRepository.findById(request.getCourseId())
                        .orElseThrow(() -> new RuntimeException("Course not found")))
                .lecturer(lecturer)
                .build();

        assignmentRepository.save(assignment);
        return AssignmentResponse.from(assignment);
    }

    public AssignmentResponse update(Long id, AssignmentRequest request) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (request.getTitle() != null) {
            assignment.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            assignment.setDescription(request.getDescription());
        }
        if (request.getDeadline() != null) {
            assignment.setDeadline(request.getDeadline());
        }
        if (request.getCourseId() != null) {
            assignment.setCourse(courseRepository.findById(request.getCourseId())
                    .orElseThrow(() -> new RuntimeException("Course not found")));
        }
        if (request.getLecturerId() != null) {
            User lecturer = userRepository.findById(request.getLecturerId())
                    .orElseThrow(() -> new RuntimeException("Lecturer not found"));
            if (lecturer.getRole() != Role.LECTURER && lecturer.getRole() != Role.ADMIN) {
                throw new RuntimeException("Assignment owner must be lecturer or admin");
            }
            assignment.setLecturer(lecturer);
        }

        assignmentRepository.save(assignment);
        return AssignmentResponse.from(assignment);
    }

    public void delete(Long id) {
        if (!assignmentRepository.existsById(id)) {
            throw new RuntimeException("Assignment not found");
        }
        assignmentRepository.deleteById(id);
    }

    public List<AssignmentResponse> getAll(Long courseId) {
        List<Assignment> assignments = courseId == null
                ? assignmentRepository.findAll()
                : assignmentRepository.findByCourseId(courseId);
        return assignments.stream().map(AssignmentResponse::from).toList();
    }

    public AssignmentResponse getById(Long id) {
        return AssignmentResponse.from(
                assignmentRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Assignment not found")));
    }
}
