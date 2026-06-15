package com.example.project.controller;

import com.example.project.dto.response.SubmissionResponse;
import com.example.project.service.SubmissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SubmissionControllerTest {

    @Mock
    private SubmissionService submissionService;

    @Mock
    private Authentication authentication;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SubmissionController(submissionService)).build();
    }

    @Test
    void shouldAcceptMultipartSubmission() throws Exception {
        when(authentication.getName()).thenReturn("student@example.com");
        when(submissionService.submit(any(), any(), anyString())).thenReturn(SubmissionResponse.builder().id(1L).fileUrl("https://res.cloudinary.com/demo/file.pdf").build());

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "report.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "content".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/submissions")
                        .file(file)
                        .param("assignmentId", "100")
                        .principal(authentication))
                .andExpect(status().isCreated());

        verify(submissionService).submit(any(), any(), anyString());
    }
}
