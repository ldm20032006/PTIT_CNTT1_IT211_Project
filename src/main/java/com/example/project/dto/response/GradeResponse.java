package com.example.project.dto.response;

import com.example.project.entity.Grade;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GradeResponse {
    private Long id;
    private Double score;
    private String feedback;
    private String studentName;
    private String courseName;
    private String assignmentTitle;

    public static GradeResponse from(Grade grade) {
        return GradeResponse.builder()
                .id(grade.getId())
                .score(grade.getScore())
                .feedback(grade.getFeedback())
                .studentName(grade.getSubmission().getStudent().getFullName())
                .courseName(grade.getSubmission().getCourse() == null ? null : grade.getSubmission().getCourse().getCourseName())
                .assignmentTitle(grade.getSubmission().getAssignment() == null ? null : grade.getSubmission().getAssignment().getTitle())
                .build();
    }
}
