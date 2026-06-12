package com.example.project.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "submissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String githubUrl;

    private String fileUrl;

    private LocalDateTime submittedAt;

    @ManyToOne
    private User student;

    @ManyToOne
    private Course course;

    @ManyToOne
    private Assignment assignment;
}
