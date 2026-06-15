package com.example.project.service;

import org.springframework.web.multipart.MultipartFile;

public interface SubmissionFileStorageService {
    String upload(MultipartFile file);
}
