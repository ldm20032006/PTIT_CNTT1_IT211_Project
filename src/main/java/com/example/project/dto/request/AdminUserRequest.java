package com.example.project.dto.request;

import com.example.project.entity.Role;
import lombok.Data;

@Data
public class AdminUserRequest {
    private String fullName;
    private String email;
    private String password;
    private Role role;
    private Boolean active;
}
