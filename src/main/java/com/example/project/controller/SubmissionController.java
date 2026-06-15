package com.example.project.controller;

import com.example.project.dto.request.SubmissionRequest;
import com.example.project.dto.response.ApiResponse;
import com.example.project.dto.response.SubmissionResponse;
import com.example.project.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping(consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<SubmissionResponse>> submit(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long assignmentId,
            @RequestPart("file") MultipartFile file,
            Authentication authentication){

        SubmissionRequest request = new SubmissionRequest();
        request.setStudentId(studentId);
        request.setCourseId(courseId);
        request.setAssignmentId(assignmentId);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Created successfully",
                submissionService.submit(
                request,
                file,
                authentication.getName())));
    }
}
