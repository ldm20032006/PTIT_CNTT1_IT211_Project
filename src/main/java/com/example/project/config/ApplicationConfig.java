package com.example.project.config;

import com.example.project.entity.Role;
import com.example.project.entity.User;
import com.example.project.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ApplicationConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    CommandLineRunner initAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepository.findByEmail(
                    "admin@gmail.com").isEmpty()) {

                User admin = User.builder()
                        .fullName("Administrator")
                        .email("admin@gmail.com")
                        .password(
                                passwordEncoder.encode("123456"))
                        .role(Role.ADMIN)
                        .active(true)
                        .build();

                userRepository.save(admin);
            }
        };
    }
}
