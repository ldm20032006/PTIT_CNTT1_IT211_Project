package com.example.project.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssignmentRequest {
    private String title;
    private String description;
    private LocalDateTime deadline;
    private Long courseId;
    private Long lecturerId;
}
