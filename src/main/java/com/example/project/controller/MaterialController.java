package com.example.project.controller;

import com.example.project.entity.Material;
import com.example.project.dto.response.ApiResponse;
import com.example.project.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Material>> create(
            @RequestParam String title,
            @RequestParam Long courseId,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Created successfully", materialService.create(title, courseId, file)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Material>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Success", materialService.getAll()));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<Material>>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Success", materialService.getByCourse(courseId)));
    }
}
