package com.example.project.service;

import com.example.project.dto.request.ChangePasswordRequest;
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
        //ktra email tồn tại
        if (userRepository    .existsByEmail(
                request.getEmail())) {

            throw new RuntimeException(
                    "Email already exists");
        }
        // Tạo mới user
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT)
                .active(true)
                .build();

        userRepository.save(user); // Lưu vào db

        return UserResponse.from(user);// Trả về response
    }
// Lấy danh sách user có phân trang
    public Page<UserResponse> getAllUsers(
            int page,
            int size){

        return userRepository
                .findAll(PageRequest.of(page,size))
                .map(UserResponse::from);
    }
// Tìm kiếm user theo tên
    public List<UserResponse> searchUser(
            String keyword){

        return userRepository
                .findByFullNameContainingIgnoreCase(keyword)// Tìm kiếm theo tên, không phân biệt hoa thường
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    public void deleteUser(Long id){

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));// Tìm kiếm user theo id

        user.setActive(false); //vô hiệu hoá user

        userRepository.save(user);// Cập nhật lại db
    }

    public void changePassword(
            ChangePasswordRequest request){

        User user = userRepository
                .findById(request.getUserId())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));// Tìm kiếm user theo id

        if(!passwordEncoder.matches(
                request.getOldPassword(),
                user.getPassword())){

            throw new RuntimeException(
                    "Old password incorrect");// Kiểm tra mật khẩu cũ có đúng không
        }

        user.setPassword(
                passwordEncoder.encode(
                        request.getNewPassword()));

        userRepository.save(user);
    }
}
