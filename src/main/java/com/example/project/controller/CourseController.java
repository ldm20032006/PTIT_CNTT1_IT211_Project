package com.example.project.controller;

import com.example.project.dto.request.CourseRequest;
import com.example.project.dto.request.CourseUpdateRequest;
import com.example.project.dto.response.CourseResponse;
import com.example.project.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    public CourseResponse create(
            @RequestBody CourseRequest request){

        return courseService.create(request);
    }

    @GetMapping
    public Page<CourseResponse> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String keyword){

        if (keyword != null && !keyword.isBlank()) {
            return courseService.search(keyword, page, size);
        }

        return courseService.getAll(page, size);
    }

    @PutMapping("/{id}")
    public CourseResponse update(
            @PathVariable Long id,
            @RequestBody CourseUpdateRequest request) {
        return courseService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        courseService.delete(id);
        return "Delete success";
    }
}
