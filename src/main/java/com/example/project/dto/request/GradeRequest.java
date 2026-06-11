package com.example.project.dto.request;

import lombok.Data;

@Data
public class GradeRequest {

    private Long submissionId;

    private Double score;

    private String feedback;
}