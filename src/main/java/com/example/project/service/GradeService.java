package com.example.project.service;

import com.example.project.dto.request.GradeRequest;
import com.example.project.entity.Grade;
import com.example.project.entity.Submission;
import com.example.project.repository.GradeRepository;
import com.example.project.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GradeService {

    private final GradeRepository gradeRepository;
    private final SubmissionRepository submissionRepository;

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
}
