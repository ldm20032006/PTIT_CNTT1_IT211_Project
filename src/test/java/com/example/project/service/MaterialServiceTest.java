package com.example.project.service;

import com.example.project.entity.Course;
import com.example.project.entity.Material;
import com.example.project.repository.CourseRepository;
import com.example.project.repository.MaterialRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MaterialServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void createShouldStoreMultipartFileAndSaveMaterial() throws Exception {
        MaterialRepository materialRepository = mock(MaterialRepository.class);
        CourseRepository courseRepository = mock(CourseRepository.class);
        MaterialService materialService = new MaterialService(materialRepository, courseRepository);

        ReflectionTestUtils.setField(materialService, "uploadDir", tempDir.resolve("materials").toString());

        Course course = Course.builder().id(1L).courseName("Java").build();
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(materialRepository.save(any(Material.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "lecture-notes.pdf",
                "application/pdf",
                "sample content".getBytes()
        );

        Material saved = materialService.create("Lecture Notes", 1L, file);

        assertEquals("Lecture Notes", saved.getTitle());
        assertEquals(course, saved.getCourse());
        assertTrue(Files.exists(Path.of(saved.getFileUrl())));

        ArgumentCaptor<Material> captor = ArgumentCaptor.forClass(Material.class);
        org.mockito.Mockito.verify(materialRepository).save(captor.capture());
        assertEquals("Lecture Notes", captor.getValue().getTitle());
    }
}
