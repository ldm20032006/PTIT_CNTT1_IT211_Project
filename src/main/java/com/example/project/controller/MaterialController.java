package com.example.project.controller;

import com.example.project.dto.request.MaterialRequest;
import com.example.project.entity.Material;
import com.example.project.repository.CourseRepository;
import com.example.project.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialRepository materialRepository;
    private final CourseRepository courseRepository;

    @PostMapping
    public Material create(@RequestBody MaterialRequest request) {
        if (request.getCourseId() == null) {
            throw new RuntimeException("Course is required");
        }
        return materialRepository.save(
                Material.builder()
                        .title(request.getTitle())
                        .fileUrl(request.getFileUrl())
                        .course(courseRepository.findById(request.getCourseId())
                                .orElseThrow(() -> new RuntimeException("Course not found")))
                        .build()
        );
    }

    @GetMapping
    public List<Material> getAll() {
        return materialRepository.findAll();
    }

    @GetMapping("/course/{courseId}")
    public List<Material> getByCourse(@PathVariable Long courseId) {
        return materialRepository.findByCourseId(courseId);
    }
}
