package com.example.project.dto.response;

import com.example.project.entity.Assignment;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AssignmentResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime deadline;
    private String courseName;
    private String lecturerName;

    public static AssignmentResponse from(Assignment assignment) {
        return AssignmentResponse.builder()
                .id(assignment.getId())
                .title(assignment.getTitle())
                .description(assignment.getDescription())
                .deadline(assignment.getDeadline())
                .courseName(assignment.getCourse() == null ? null : assignment.getCourse().getCourseName())
                .lecturerName(assignment.getLecturer() == null ? null : assignment.getLecturer().getFullName())
                .build();
    }
}
