package com.example.project.controller;

import com.example.project.dto.request.ChangePasswordRequest;
import com.example.project.dto.response.UserResponse;
import com.example.project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public Page<UserResponse> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size){

        return userService.getAllUsers(page,size);
    }

    @GetMapping("/search")
    public List<UserResponse> search(
            @RequestParam String keyword){

        return userService.searchUser(keyword);
    }

    @DeleteMapping("/{id}")
    public String deleteUser(
            @PathVariable Long id){

        userService.deleteUser(id);

        return "Delete success";
    }

    @PostMapping("/change-password")
    public String changePassword(
            @RequestBody ChangePasswordRequest request){

        userService.changePassword(request);

        return "Password changed";
    }

}