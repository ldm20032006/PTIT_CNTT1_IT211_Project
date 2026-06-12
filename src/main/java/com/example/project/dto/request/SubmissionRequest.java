package com.example.project.dto.request;

import lombok.Data;

@Data
public class SubmissionRequest {

    private Long studentId;
    private Long courseId;
    private Long assignmentId;

    private String githubUrl;
    private String fileUrl;
}
