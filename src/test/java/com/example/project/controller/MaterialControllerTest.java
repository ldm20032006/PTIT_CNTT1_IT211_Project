package com.example.project.controller;

import com.example.project.entity.Material;
import com.example.project.service.MaterialService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MaterialControllerTest {

    @Mock
    private MaterialService materialService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MaterialController(materialService)).build();
    }

    @Test
    void shouldAcceptMultipartUpload() throws Exception {
        Material material = Material.builder()
                .id(1L)
                .title("Lecture Notes")
                .fileUrl("uploads/materials/file.pdf")
                .build();
        when(materialService.create(any(), any(), any())).thenReturn(material);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "lecture-notes.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "content".getBytes()
        );

        var request = multipart("/api/v1/materials")
                .file(file)
                .param("title", "Lecture Notes")
                .param("courseId", "1");

        mockMvc.perform(request)
                .andExpect(status().isCreated());

        ArgumentCaptor<String> titleCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Long> courseCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<org.springframework.web.multipart.MultipartFile> fileCaptor =
                ArgumentCaptor.forClass(org.springframework.web.multipart.MultipartFile.class);
        verify(materialService).create(titleCaptor.capture(), courseCaptor.capture(), fileCaptor.capture());
        assertEquals("Lecture Notes", titleCaptor.getValue());
        assertEquals(1L, courseCaptor.getValue());
        assertEquals("lecture-notes.pdf", fileCaptor.getValue().getOriginalFilename());
    }
}
