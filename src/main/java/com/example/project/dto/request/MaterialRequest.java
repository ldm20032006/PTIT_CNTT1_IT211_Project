package com.example.project.dto.request;

import lombok.Data;

@Data
public class MaterialRequest {
    private String title;
    private String fileUrl;
    private Long courseId;
}
