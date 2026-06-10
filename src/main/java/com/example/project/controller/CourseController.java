package com.example.project.controller;

import com.example.project.dto.request.CourseRequest;
import com.example.project.dto.response.CourseResponse;
import com.example.project.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public List<CourseResponse> getAll(){

        return courseService.getAll();
    }
}