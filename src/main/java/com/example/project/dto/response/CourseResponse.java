package com.example.project.dto.response;

import com.example.project.entity.Course;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CourseResponse {

    private Long id;
    private String courseName;
    private String description;

    public static CourseResponse from(
            Course course){

        return CourseResponse.builder()
                .id(course.getId())
                .courseName(course.getCourseName())
                .description(course.getDescription())
                .build();
    }
}