package com.example.project.service;

import com.example.project.dto.request.SubmissionRequest;
import com.example.project.dto.response.SubmissionResponse;
import com.example.project.entity.Assignment;
import com.example.project.entity.Course;
import com.example.project.entity.Role;
import com.example.project.entity.Submission;
import com.example.project.entity.User;
import com.example.project.repository.AssignmentRepository;
import com.example.project.repository.CourseRepository;
import com.example.project.repository.SubmissionRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;

    public SubmissionResponse submit(
            SubmissionRequest request,
            String studentEmail){

        if ((request.getGithubUrl() == null || request.getGithubUrl().isBlank())
                && (request.getFileUrl() == null || request.getFileUrl().isBlank())) {
            throw new RuntimeException("Github URL or file URL is required");
        }

        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        if (student.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can submit");
        }
        if (request.getStudentId() != null && !request.getStudentId().equals(student.getId())) {
            throw new RuntimeException("Cannot submit for another student");
        }

        Assignment assignment = null;
        Course course = null;
        if (request.getAssignmentId() != null) {
            assignment = assignmentRepository.findById(request.getAssignmentId())
                    .orElseThrow(() -> new RuntimeException("Assignment not found"));
            course = assignment.getCourse();
        } else {
            if (request.getCourseId() == null) {
                throw new RuntimeException("Course or assignment is required");
            }
            course = courseRepository.findById(request.getCourseId())
                    .orElseThrow(() -> new RuntimeException("Course not found"));
        }

        Submission submission =
                Submission.builder()
                        .student(student)
                        .course(course)
                        .assignment(assignment)
                        .githubUrl(
                                request.getGithubUrl())
                        .fileUrl(
                                request.getFileUrl())
                        .submittedAt(
                                java.time.LocalDateTime.now())
                        .build();

        submissionRepository.save(submission);

        return SubmissionResponse.from(
                submission);
    }
}
