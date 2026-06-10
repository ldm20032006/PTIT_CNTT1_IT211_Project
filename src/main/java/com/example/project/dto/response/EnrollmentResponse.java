package com.example.project.dto.response;

import com.example.project.entity.Enrollment;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EnrollmentResponse {

    private Long enrollmentId;
    private String studentName;
    private String courseName;

    public static EnrollmentResponse from(
            Enrollment enrollment){

        return EnrollmentResponse.builder()
                .enrollmentId(
                        enrollment.getId())
                .studentName(
                        enrollment.getStudent()
                                .getFullName())
                .courseName(
                        enrollment.getCourse()
                                .getCourseName())
                .build();
    }
}