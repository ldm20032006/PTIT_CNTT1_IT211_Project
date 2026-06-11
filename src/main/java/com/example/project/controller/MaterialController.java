package com.example.project.controller;

import com.example.project.entity.Material;
import com.example.project.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialRepository materialRepository;

    @PostMapping
    public Material create(
            @RequestBody Material material){

        return materialRepository.save(
                material);
    }

    @GetMapping
    public List<Material> getAll(){

        return materialRepository.findAll();
    }
}
