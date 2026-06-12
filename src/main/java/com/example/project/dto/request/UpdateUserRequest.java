package com.example.project.dto.request;

import com.example.project.entity.Role;
import lombok.Data;

@Data
public class UpdateUserRequest {
    private String fullName;
    private String email;
    private Role role;
    private Boolean active;
}
