package com.example.project.service;

import com.example.project.dto.request.LoginRequest;
import com.example.project.dto.request.ResetPasswordRequest;
import com.example.project.dto.response.LoginResponse;
import com.example.project.entity.User;
import com.example.project.entity.TokenBlacklist;
import com.example.project.repository.TokenBlacklistRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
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
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || token.isBlank()) {
            throw new RuntimeException("Token is required");
        }
        if (!tokenBlacklistRepository.existsByToken(token)) {
            tokenBlacklistRepository.save(
                    TokenBlacklist.builder()
                            .token(token)
                            .build()
            );
        }
    }


// Làm mới access token bằng refresh token
    public LoginResponse refreshToken(
            String refreshToken){

        if (tokenBlacklistRepository.existsByToken(refreshToken)) {
            throw new RuntimeException("Refresh token revoked");
        }
        if (!jwtService.isTokenType(refreshToken, "refresh")) {
            throw new RuntimeException("Invalid refresh token");
        }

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

        String newRefreshToken =
                jwtService.generateRefreshToken(
                        user.getEmail());

        tokenBlacklistRepository.save(
                TokenBlacklist.builder()
                        .token(refreshToken)
                        .build()
        );

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    public String forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String resetToken = UUID.randomUUID().toString();
        user.setResetPasswordToken(resetToken);
        user.setResetPasswordTokenExpiry(LocalDateTime.now().plusMinutes(30));
        userRepository.save(user);
        return resetToken;
    }

    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getResetPasswordToken() == null
                || !user.getResetPasswordToken().equals(request.getResetToken())) {
            throw new RuntimeException("Invalid reset token");
        }

        if (user.getResetPasswordTokenExpiry() == null
                || user.getResetPasswordTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reset token expired");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetPasswordToken(null);
        user.setResetPasswordTokenExpiry(null);
        userRepository.save(user);
    }
}
