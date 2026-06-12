package com.example.project.dto.request;

import lombok.Data;

@Data
public class CourseUpdateRequest {
    private String courseName;
    private String description;
    private Long lecturerId;
}
