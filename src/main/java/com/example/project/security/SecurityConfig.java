package com.example.project.security;

import com.example.project.dto.response.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint())
                        .accessDeniedHandler(accessDeniedHandler()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/login",
                                "/api/v1/auth/register",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/forgot-password",
                                "/api/v1/auth/reset-password").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/courses/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/assignments/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/grades/me").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.POST, "/api/v1/enrollments/**", "/api/v1/submissions/**").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.POST, "/api/v1/grades/**", "/api/v1/materials/**").hasAnyRole("LECTURER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/assignments/**").hasAnyRole("LECTURER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/assignments/**").hasAnyRole("LECTURER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/assignments/**").hasAnyRole("LECTURER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/courses/**").hasAnyRole("LECTURER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/courses/**").hasAnyRole("LECTURER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/courses/**").hasAnyRole("LECTURER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/users/change-password").authenticated()
                        .requestMatchers("/api/v1/users/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> writeError(response, HttpServletResponse.SC_UNAUTHORIZED,
                "Unauthorized", authException.getMessage(), request);
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> writeError(response, HttpServletResponse.SC_FORBIDDEN,
                "Forbidden", accessDeniedException.getMessage(), request);
    }

    private void writeError(HttpServletResponse response, int status, String error, String message, HttpServletRequest request) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErrorResponse body = ErrorResponse.builder()
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")))
                .status(status)
                .error(error)
                .message(message)
                .path(request.getRequestURI())
                .build();
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
