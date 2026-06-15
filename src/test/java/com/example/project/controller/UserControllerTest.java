package com.example.project.controller;

import com.example.project.dto.request.AdminUserRequest;
import com.example.project.dto.request.ChangePasswordRequest;
import com.example.project.dto.request.UpdateUserRequest;
import com.example.project.dto.response.ApiResponse;
import com.example.project.dto.response.UserResponse;
import com.example.project.entity.Role;
import com.example.project.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.data.domain.Page;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    private UserController userController;
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        userController = new UserController(userService);
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void shouldReturnUsersPage() {
        UserResponse response = UserResponse.builder()
                .id(1L)
                .fullName("Alice")
                .email("alice@example.com")
                .role(Role.ADMIN)
                .active(true)
                .build();
        Page<UserResponse> page = new PageImpl<>(List.of(response));
        when(userService.getAllUsers(0, 5)).thenReturn(page);

        ResponseEntity<ApiResponse<Page<UserResponse>>> result = userController.getAllUsers(0, 5);
        assertEquals(page, result.getBody().getData());
        verify(userService).getAllUsers(0, 5);
    }

    @Test
    void shouldSearchUsers() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(2L)
                .fullName("Bob Smith")
                .email("bob@example.com")
                .role(Role.STUDENT)
                .active(true)
                .build();
        when(userService.searchUser("bob")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/users/search").param("keyword", "bob"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].fullName").value("Bob Smith"));
    }

    @Test
    void shouldCreateUser() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(3L)
                .fullName("Lecturer One")
                .email("lecturer@example.com")
                .role(Role.LECTURER)
                .active(true)
                .build();
        when(userService.createUser(any(AdminUserRequest.class))).thenReturn(response);

        AdminUserRequest request = new AdminUserRequest();
        request.setFullName("Lecturer One");
        request.setEmail("lecturer@example.com");
        request.setPassword("secret12");
        request.setRole(Role.LECTURER);
        request.setActive(true);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("lecturer@example.com"));
    }

    @Test
    void shouldUpdateUser() throws Exception {
        UserResponse response = UserResponse.builder()
                .id(4L)
                .fullName("New Name")
                .email("new@example.com")
                .role(Role.ADMIN)
                .active(false)
                .build();
        when(userService.updateUser(eq(4L), any(UpdateUserRequest.class))).thenReturn(response);

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFullName("New Name");
        request.setEmail("new@example.com");
        request.setRole(Role.ADMIN);
        request.setActive(false);

        mockMvc.perform(put("/api/v1/users/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("new@example.com"));
    }

    @Test
    void shouldDeleteUser() throws Exception {
        mockMvc.perform(delete("/api/v1/users/5"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(5L);
    }

    @Test
    void shouldChangePassword() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUserId(6L);
        request.setOldPassword("oldpass");
        request.setNewPassword("newpass");

        mockMvc.perform(post("/api/v1/users/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(userService).changePassword(any(ChangePasswordRequest.class));
    }
}
