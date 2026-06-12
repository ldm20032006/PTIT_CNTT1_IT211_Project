package com.example.project.controller;

import com.example.project.dto.request.LoginRequest;
import com.example.project.dto.request.ForgotPasswordRequest;
import com.example.project.dto.request.RegisterRequest;
import com.example.project.dto.request.ResetPasswordRequest;
import com.example.project.dto.response.LoginResponse;
import com.example.project.dto.response.UserResponse;
import com.example.project.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.project.service.AuthService;
import com.example.project.dto.request.RefreshTokenRequest;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid
            @RequestBody RegisterRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request){

        return ResponseEntity.ok(
                authService.login(request));
    }

    @PostMapping("/logout")
    public String logout(
            @RequestHeader("Authorization")
            String authHeader){

        String token = authHeader.substring(7);

        authService.logout(token);

        return "Logout successful";
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse>
    refreshToken(
            @RequestBody
            RefreshTokenRequest request){

        return ResponseEntity.ok(
                authService.refreshToken(
                        request.getRefreshToken()));
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request.getEmail());
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return "Password reset successful";
    }
}
