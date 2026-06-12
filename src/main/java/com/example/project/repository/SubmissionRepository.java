package com.example.project.repository;

import com.example.project.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository
        extends JpaRepository<Submission,Long> {
    List<Submission> findByStudentEmail(String email);
}
