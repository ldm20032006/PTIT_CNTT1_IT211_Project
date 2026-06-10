package com.example.project.service;

import com.example.project.dto.request.CourseRequest;
import com.example.project.dto.response.CourseResponse;
import com.example.project.entity.Course;
import com.example.project.entity.User;
import com.example.project.repository.CourseRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseResponse create(
            CourseRequest request){

        User lecturer =
                userRepository.findById(
                                request.getLecturerId())
                        .orElseThrow();

        Course course = Course.builder()
                .courseName(
                        request.getCourseName())
                .description(
                        request.getDescription())
                .lecturer(lecturer)
                .build();

        courseRepository.save(course);

        return CourseResponse.from(course);
    }

    public List<CourseResponse> getAll(){

        return courseRepository.findAll()
                .stream()
                .map(CourseResponse::from)
                .toList();
    }
}