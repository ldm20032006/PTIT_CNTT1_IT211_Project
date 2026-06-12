package com.example.project.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/auth/login",
                                "/api/v1/auth/register",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/forgot-password",
                                "/api/v1/auth/reset-password"
                        ).permitAll()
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
}
