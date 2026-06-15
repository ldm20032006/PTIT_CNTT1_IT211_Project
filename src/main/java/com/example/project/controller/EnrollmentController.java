package com.example.project.controller;

import com.example.project.dto.request.EnrollmentRequest;
import com.example.project.dto.response.ApiResponse;
import com.example.project.dto.response.EnrollmentResponse;
import com.example.project.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(
            @RequestBody EnrollmentRequest request){

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Created successfully", enrollmentService.enroll(request)));
    }
}
