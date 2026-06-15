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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private static final long MAX_FILE_SIZE_BYTES = 15L * 1024 * 1024;

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final SubmissionFileStorageService fileStorageService;

    public SubmissionResponse submit(
            SubmissionRequest request,
            MultipartFile file,
            String studentEmail){

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is required");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new RuntimeException("File size must be 15MB or smaller");
        }

        validateSubmissionFile(file);

        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        if (student.getRole() != Role.STUDENT) {
            throw new RuntimeException("Only students can submit");
        }
        if (request.getStudentId() != null && !request.getStudentId().equals(student.getId())) {
            throw new RuntimeException("Cannot submit for another student");
        }

        Assignment assignment = null;
        Course course = null;
        if (request.getAssignmentId() != null) {
            assignment = assignmentRepository.findById(request.getAssignmentId())
                    .orElseThrow(() -> new RuntimeException("Assignment not found"));
            course = assignment.getCourse();
        } else {
            if (request.getCourseId() == null) {
                throw new RuntimeException("Course or assignment is required");
            }
            course = courseRepository.findById(request.getCourseId())
                    .orElseThrow(() -> new RuntimeException("Course not found"));
        }

        String fileUrl = fileStorageService.upload(file);

        Submission submission =
                Submission.builder()
                        .student(student)
                        .course(course)
                        .assignment(assignment)
                        .fileUrl(fileUrl)
                        .submittedAt(
                                java.time.LocalDateTime.now())
                        .build();

        submissionRepository.save(submission);

        return SubmissionResponse.from(
                submission);
    }

    private void validateSubmissionFile(MultipartFile file) {
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String lowerName = originalName.toLowerCase(Locale.ROOT);
        boolean allowedExtension = lowerName.endsWith(".pdf")
                || lowerName.endsWith(".doc")
                || lowerName.endsWith(".docx");

        if (!allowedExtension) {
            throw new RuntimeException("Only PDF, DOC, or DOCX files are allowed");
        }
    }

}
