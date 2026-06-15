package com.example.project.controller;

import com.example.project.dto.request.CourseRequest;
import com.example.project.dto.request.CourseUpdateRequest;
import com.example.project.dto.response.ApiResponse;
import com.example.project.dto.response.CourseResponse;
import com.example.project.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponse>> create(
            @RequestBody CourseRequest request){

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Created successfully", courseService.create(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<CourseResponse>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String keyword){

        if (keyword != null && !keyword.isBlank()) {
            return ResponseEntity.ok(ApiResponse.success("Success", courseService.search(keyword, page, size)));
        }

        return ResponseEntity.ok(ApiResponse.success("Success", courseService.getAll(page, size)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> update(
            @PathVariable Long id,
            @RequestBody CourseUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Updated successfully", courseService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
