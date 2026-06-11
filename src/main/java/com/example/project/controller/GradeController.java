package com.example.project.controller;

import com.example.project.dto.request.GradeRequest;
import com.example.project.entity.Grade;
import com.example.project.service.GradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @PostMapping
    public Grade grade(
            @RequestBody GradeRequest request){

        return gradeService.grade(request);
    }
}
