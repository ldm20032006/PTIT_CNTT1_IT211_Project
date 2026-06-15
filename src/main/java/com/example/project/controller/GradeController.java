package com.example.project.controller;

import com.example.project.dto.request.GradeRequest;
import com.example.project.dto.response.ApiResponse;
import com.example.project.dto.response.GradeResponse;
import com.example.project.entity.Grade;
import com.example.project.service.GradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @PostMapping
    public ResponseEntity<ApiResponse<Grade>> grade(
            @RequestBody GradeRequest request){

        return ResponseEntity.ok(ApiResponse.success("Graded successfully", gradeService.grade(request)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<GradeResponse>>> myGrades(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Success", gradeService.getMyGrades(authentication.getName())));
    }
}
