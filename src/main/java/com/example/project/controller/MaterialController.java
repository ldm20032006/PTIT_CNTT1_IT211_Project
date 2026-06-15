package com.example.project.controller;

import com.example.project.entity.Material;
import com.example.project.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Material create(
            @RequestParam String title,
            @RequestParam Long courseId,
            @RequestPart("file") MultipartFile file) {
        return materialService.create(title, courseId, file);
    }

    @GetMapping
    public List<Material> getAll() {
        return materialService.getAll();
    }

    @GetMapping("/course/{courseId}")
    public List<Material> getByCourse(@PathVariable Long courseId) {
        return materialService.getByCourse(courseId);
    }
}
