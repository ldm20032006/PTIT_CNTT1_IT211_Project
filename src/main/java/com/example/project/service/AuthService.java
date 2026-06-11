package com.example.project.service;

import com.example.project.dto.request.LoginRequest;
import com.example.project.dto.response.LoginResponse;
import com.example.project.entity.User;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse login(
            LoginRequest request){

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Email not found"));

        if(!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())){

            throw new RuntimeException(
                    "Invalid password");
        }
// Tạo access token và refresh token
        String accessToken =
                jwtService.generateAccessToken(
                        user.getEmail()
                );


// Access token thường có thời gian sống ngắn, ví dụ 15 phút
        String refreshToken =
                jwtService.generateRefreshToken(
                        user.getEmail()
                );


// Refresh token có thời gian sống dài hơn, ví dụ 7 ngày
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
// Đăng xuất bằng cách invalid token (cách đơn giản là lưu token vào blacklist)
    public void logout(String token){
        System.out.println("Logout token: "+ token);
    }


// Làm mới access token bằng refresh token
    public LoginResponse refreshToken(
            String refreshToken){

        String email =
                jwtService.extractEmail(
                        refreshToken);

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        String newAccessToken =
                jwtService.generateAccessToken(
                        user.getEmail());

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }
}