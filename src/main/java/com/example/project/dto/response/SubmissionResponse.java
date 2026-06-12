package com.example.project.dto.response;

import com.example.project.entity.Submission;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubmissionResponse {

    private Long id;
    private String studentName;
    private String courseName;
    private String assignmentTitle;
    private String githubUrl;
    private String fileUrl;

    public static SubmissionResponse from(Submission submission) {
        return SubmissionResponse.builder()
                .id(submission.getId())
                .studentName(submission.getStudent().getFullName())
                .courseName(submission.getCourse() == null ? null : submission.getCourse().getCourseName())
                .assignmentTitle(submission.getAssignment() == null ? null : submission.getAssignment().getTitle())
                .githubUrl(submission.getGithubUrl())
                .fileUrl(submission.getFileUrl())
                .build();
    }
}
