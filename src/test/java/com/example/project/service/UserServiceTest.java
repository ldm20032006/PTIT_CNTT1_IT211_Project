package com.example.project.service;

import com.example.project.dto.request.AdminUserRequest;
import com.example.project.dto.request.ChangePasswordRequest;
import com.example.project.dto.request.RegisterRequest;
import com.example.project.dto.request.UpdateUserRequest;
import com.example.project.dto.response.UserResponse;
import com.example.project.entity.Role;
import com.example.project.entity.User;
import com.example.project.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerShouldCreateStudentUser() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("John Doe");
        request.setEmail("john@example.com");
        request.setPassword("secret12");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret12")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("John Doe", captor.getValue().getFullName());
        assertEquals("john@example.com", captor.getValue().getEmail());
        assertEquals(Role.STUDENT, captor.getValue().getRole());
        assertTrue(captor.getValue().getActive());
        assertEquals("john@example.com", response.getEmail());
    }

    @Test
    void registerShouldRejectDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("John Doe");
        request.setEmail("john@example.com");
        request.setPassword("secret12");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.register(request));
        assertEquals("Email already exists", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUserShouldUseRequestedRoleAndActiveFlag() {
        AdminUserRequest request = new AdminUserRequest();
        request.setFullName("Lecturer One");
        request.setEmail("lecturer@example.com");
        request.setPassword("secret12");
        request.setRole(Role.LECTURER);
        request.setActive(false);

        when(userRepository.existsByEmail("lecturer@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret12")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.createUser(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(Role.LECTURER, captor.getValue().getRole());
        assertFalse(captor.getValue().getActive());
        assertEquals("lecturer@example.com", response.getEmail());
    }

    @Test
    void createUserShouldRequireRole() {
        AdminUserRequest request = new AdminUserRequest();
        request.setFullName("Lecturer One");
        request.setEmail("lecturer@example.com");
        request.setPassword("secret12");

        when(userRepository.existsByEmail("lecturer@example.com")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.createUser(request));
        assertEquals("Role is required", ex.getMessage());
    }

    @Test
    void getAllUsersShouldMapPageContent() {
        User user = User.builder()
                .id(1L)
                .fullName("Alice")
                .email("alice@example.com")
                .role(Role.ADMIN)
                .active(true)
                .build();
        Page<User> page = new PageImpl<>(List.of(user));
        when(userRepository.findAll(any(org.springframework.data.domain.Pageable.class))).thenReturn(page);

        Page<UserResponse> response = userService.getAllUsers(0, 5);

        assertEquals(1, response.getTotalElements());
        assertEquals("alice@example.com", response.getContent().get(0).getEmail());
    }

    @Test
    void searchUserShouldReturnMatchedUsers() {
        User user = User.builder()
                .id(2L)
                .fullName("Bob Smith")
                .email("bob@example.com")
                .role(Role.STUDENT)
                .active(true)
                .build();
        when(userRepository.findByFullNameContainingIgnoreCase("bob")).thenReturn(List.of(user));

        List<UserResponse> response = userService.searchUser("bob");

        assertEquals(1, response.size());
        assertEquals("Bob Smith", response.get(0).getFullName());
    }

    @Test
    void deleteUserShouldDeactivateAccount() {
        User user = User.builder().id(3L).active(true).build();
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));

        userService.deleteUser(3L);

        assertFalse(user.getActive());
        verify(userRepository).save(user);
    }

    @Test
    void updateUserShouldChangeMutableFields() {
        User user = User.builder()
                .id(4L)
                .fullName("Old Name")
                .email("old@example.com")
                .role(Role.STUDENT)
                .active(true)
                .build();
        UpdateUserRequest request = new UpdateUserRequest();
        request.setFullName("New Name");
        request.setEmail("new@example.com");
        request.setRole(Role.ADMIN);
        request.setActive(false);

        when(userRepository.findById(4L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.updateUser(4L, request);

        assertEquals("New Name", user.getFullName());
        assertEquals("new@example.com", user.getEmail());
        assertEquals(Role.ADMIN, user.getRole());
        assertFalse(user.getActive());
        assertEquals("new@example.com", response.getEmail());
    }

    @Test
    void changePasswordShouldEncodeAndPersistNewPassword() {
        User user = User.builder()
                .id(5L)
                .password("old-encoded")
                .build();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setUserId(5L);
        request.setOldPassword("oldpass");
        request.setNewPassword("newpass");

        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldpass", "old-encoded")).thenReturn(true);
        when(passwordEncoder.encode("newpass")).thenReturn("new-encoded");

        userService.changePassword(request);

        assertEquals("new-encoded", user.getPassword());
        verify(userRepository).save(user);
    }
}
