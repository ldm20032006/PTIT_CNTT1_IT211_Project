package com.example.project.entity;

import jakarta.persistence.*;
import lombok.*;
import com.example.project.entity.Role;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    private Boolean active;

    private String resetPasswordToken;

    private java.time.LocalDateTime resetPasswordTokenExpiry;
}
