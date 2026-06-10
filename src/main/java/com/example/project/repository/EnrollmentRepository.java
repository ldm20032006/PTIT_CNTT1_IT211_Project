package com.example.project.repository;

import com.example.project.entity.Course;
import com.example.project.entity.Enrollment;
import com.example.project.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByStudentAndCourse(
            User student,
            Course course
    );
}
