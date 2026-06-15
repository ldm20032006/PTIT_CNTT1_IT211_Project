package com.example.project.service;

import com.example.project.entity.Course;
import com.example.project.entity.Material;
import com.example.project.repository.CourseRepository;
import com.example.project.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final CourseRepository courseRepository;

    @Value("${app.upload.material-dir:uploads/materials}")
    private String uploadDir;

    public Material create(String title, Long courseId, MultipartFile file) {
        if (courseId == null) {
            throw new RuntimeException("Course is required");
        }
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is required");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        String storedPath = storeFile(file);

        Material material = Material.builder()
                .title(title)
                .fileUrl(storedPath)
                .course(course)
                .build();

        return materialRepository.save(material);
    }

    public List<Material> getAll() {
        return materialRepository.findAll();
    }

    public List<Material> getByCourse(Long courseId) {
        return materialRepository.findByCourseId(courseId);
    }

    private String storeFile(MultipartFile file) {
        try {
            Path targetDir = Path.of(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(targetDir);

            String originalName = file.getOriginalFilename() == null ? "material" : file.getOriginalFilename();
            String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
            String storedName = UUID.randomUUID() + "_" + safeName;
            Path targetFile = targetDir.resolve(storedName);

            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
            return targetFile.toString();
        } catch (IOException ex) {
            throw new RuntimeException("Cannot store file", ex);
        }
    }
}
