package com.example.project.controller;

import com.example.project.dto.request.GradeRequest;
import com.example.project.dto.response.GradeResponse;
import com.example.project.entity.Grade;
import com.example.project.service.GradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/me")
    public List<GradeResponse> myGrades(Authentication authentication) {
        return gradeService.getMyGrades(authentication.getName());
    }
}
