package com.example.project.service;

import com.example.project.dto.request.SubmissionRequest;
import com.example.project.dto.response.SubmissionResponse;
import com.example.project.entity.Course;
import com.example.project.entity.Submission;
import com.example.project.entity.User;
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
    private final SubmissionRepository submissionRepository;

    public SubmissionResponse submit(
            SubmissionRequest request){

        if ((request.getGithubUrl() == null || request.getGithubUrl().isBlank())
                && (request.getFileUrl() == null || request.getFileUrl().isBlank())) {
            throw new RuntimeException("Github URL or file URL is required");
        }

        User student = userRepository
                .findById(request.getStudentId())
                        .orElseThrow();

        Course course = courseRepository
                .findById(request.getCourseId())
                .orElseThrow();

        Submission submission =
                Submission.builder()
                        .student(student)
                        .course(course)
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
