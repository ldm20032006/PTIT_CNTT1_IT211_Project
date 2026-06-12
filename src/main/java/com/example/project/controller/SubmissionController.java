package com.example.project.controller;

import com.example.project.dto.request.SubmissionRequest;
import com.example.project.dto.response.SubmissionResponse;
import com.example.project.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping
    public SubmissionResponse submit(
            @RequestBody SubmissionRequest request,
            Authentication authentication){

        return submissionService.submit(
                request,
                authentication.getName());
    }
}
