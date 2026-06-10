package com.example.project.service;

import com.example.project.dto.request.RegisterRequest;
import com.example.project.dto.response.UserResponse;
import com.example.project.entity.User;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.project.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(
                request.getEmail())) {

            throw new RuntimeException(
                    "Email already exists");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT)
                .active(true)
                .build();

        userRepository.save(user);

        return UserResponse.from(user);
    }

    public Page<UserResponse> getAllUsers(
            int page,
            int size){

        return userRepository
                .findAll(PageRequest.of(page,size))
                .map(UserResponse::from);
    }

    public List<UserResponse> searchUser(
            String keyword){

        return userRepository.findAll()
                .stream()
                .filter(user ->
                        user.getFullName()
                                .toLowerCase()
                                .contains(keyword.toLowerCase()))
                .map(UserResponse::from)
                .toList();
    }

    public void deleteUser(Long id){

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        user.setActive(false);

        userRepository.save(user);
    }
}
