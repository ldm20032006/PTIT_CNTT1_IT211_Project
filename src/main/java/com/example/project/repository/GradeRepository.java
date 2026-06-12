package com.example.project.repository;

import com.example.project.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradeRepository
        extends JpaRepository<Grade,Long> {
    List<Grade> findBySubmissionStudentEmail(String email);
}
