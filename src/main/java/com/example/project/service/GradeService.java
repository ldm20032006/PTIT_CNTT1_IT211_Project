package com.example.project.service;

import com.example.project.dto.request.GradeRequest;
import com.example.project.dto.response.GradeResponse;
import com.example.project.entity.Grade;
import com.example.project.entity.Role;
import com.example.project.entity.Submission;
import com.example.project.entity.User;
import com.example.project.repository.GradeRepository;
import com.example.project.repository.SubmissionRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GradeService {
    private final GradeRepository gradeRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;

    public Grade grade(
            GradeRequest request){

        Submission submission =
                submissionRepository
                        .findById(
                                request.getSubmissionId())
                        .orElseThrow();

        Grade grade = Grade.builder()
                .submission(submission)
                .score(request.getScore())
                .feedback(request.getFeedback())
                .build();

        return gradeRepository.save(
                grade);
    }

    public List<GradeResponse> getMyGrades(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can view grades");
        }

        return gradeRepository.findBySubmissionStudentEmail(email)
                .stream()
                .map(GradeResponse::from)
                .toList();
    }
}
