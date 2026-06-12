package com.example.project.controller;

import com.example.project.dto.request.AssignmentRequest;
import com.example.project.dto.response.AssignmentResponse;
import com.example.project.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping
    public AssignmentResponse create(@RequestBody AssignmentRequest request) {
        return assignmentService.create(request);
    }

    @GetMapping
    public List<AssignmentResponse> getAll(@RequestParam(required = false) Long courseId) {
        return assignmentService.getAll(courseId);
    }

    @GetMapping("/{id}")
    public AssignmentResponse getById(@PathVariable Long id) {
        return assignmentService.getById(id);
    }

    @PutMapping("/{id}")
    public AssignmentResponse update(@PathVariable Long id, @RequestBody AssignmentRequest request) {
        return assignmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        assignmentService.delete(id);
        return "Delete success";
    }
}
