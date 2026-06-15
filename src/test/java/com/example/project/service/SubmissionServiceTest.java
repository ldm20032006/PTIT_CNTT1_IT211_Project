package com.example.project.service;

import com.example.project.dto.request.SubmissionRequest;
import com.example.project.dto.response.SubmissionResponse;
import com.example.project.entity.Assignment;
import com.example.project.entity.Course;
import com.example.project.entity.Role;
import com.example.project.entity.Submission;
import com.example.project.entity.User;
import com.example.project.repository.AssignmentRepository;
import com.example.project.repository.CourseRepository;
import com.example.project.repository.SubmissionRepository;
import com.example.project.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SubmissionServiceTest {

    @Test
    void submitShouldUploadFileToCloudinaryAndSaveSubmission() throws Exception {
        UserRepository userRepository = mock(UserRepository.class);
        CourseRepository courseRepository = mock(CourseRepository.class);
        AssignmentRepository assignmentRepository = mock(AssignmentRepository.class);
        SubmissionRepository submissionRepository = mock(SubmissionRepository.class);
        SubmissionFileStorageService fileStorageService = mock(SubmissionFileStorageService.class);

        SubmissionService service = new SubmissionService(
                userRepository,
                courseRepository,
                assignmentRepository,
                submissionRepository,
                fileStorageService
        );

        User student = User.builder().id(1L).fullName("Student").email("student@example.com").role(Role.STUDENT).active(true).build();
        Course course = Course.builder().id(10L).courseName("Java").build();
        Assignment assignment = Assignment.builder().id(100L).title("Project").course(course).build();

        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(assignmentRepository.findById(100L)).thenReturn(Optional.of(assignment));
        when(fileStorageService.upload(any())).thenReturn("https://res.cloudinary.com/demo/submissions/file.pdf");
        when(submissionRepository.save(any(Submission.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubmissionRequest request = new SubmissionRequest();
        request.setAssignmentId(100L);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "report.pdf",
                "application/pdf",
                "content".getBytes()
        );

        SubmissionResponse response = service.submit(request, file, "student@example.com");

        assertEquals("https://res.cloudinary.com/demo/submissions/file.pdf", response.getFileUrl());
        assertEquals("Student", response.getStudentName());
    }

    @Test
    void submitShouldRejectInvalidFileExtension() {
        UserRepository userRepository = mock(UserRepository.class);
        CourseRepository courseRepository = mock(CourseRepository.class);
        AssignmentRepository assignmentRepository = mock(AssignmentRepository.class);
        SubmissionRepository submissionRepository = mock(SubmissionRepository.class);
        SubmissionFileStorageService fileStorageService = mock(SubmissionFileStorageService.class);

        SubmissionService service = new SubmissionService(
                userRepository,
                courseRepository,
                assignmentRepository,
                submissionRepository,
                fileStorageService
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "report.exe",
                "application/octet-stream",
                "content".getBytes()
        );

        SubmissionRequest request = new SubmissionRequest();

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.submit(request, file, "student@example.com"));

        assertEquals("Only PDF, DOC, or DOCX files are allowed", ex.getMessage());
    }
}
