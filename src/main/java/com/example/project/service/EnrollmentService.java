package com.example.project.service;

import com.example.project.dto.request.EnrollmentRequest;
import com.example.project.dto.response.EnrollmentResponse;
import com.example.project.entity.Course;
import com.example.project.entity.Enrollment;
import com.example.project.entity.User;
import com.example.project.repository.CourseRepository;
import com.example.project.repository.EnrollmentRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentResponse enroll(
            EnrollmentRequest request){

        User student =
                userRepository.findById(
                                request.getStudentId())
                        .orElseThrow();

        Course course =
                courseRepository.findById(
                                request.getCourseId())
                        .orElseThrow();

        if(enrollmentRepository
                .existsByStudentAndCourse(
                        student,
                        course)){

            throw new RuntimeException(
                    "Already enrolled");
        }

        Enrollment enrollment =
                Enrollment.builder()
                        .student(student)
                        .course(course)
                        .enrolledAt(
                                LocalDateTime.now())
                        .build();

        enrollmentRepository.save(
                enrollment);

        return EnrollmentResponse
                .from(enrollment);
    }
}