package com.example.project.controller;

import com.example.project.dto.request.RefreshTokenRequest;
import com.example.project.dto.response.LoginResponse;
import com.example.project.service.AuthService;
import com.example.project.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private AuthService authService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(userService, authService)).build();
    }

    @Test
    void refreshShouldAcceptTokenFromAuthorizationHeader() throws Exception {
        when(authService.refreshToken("refresh-token")).thenReturn(
                LoginResponse.builder().accessToken("new-access").refreshToken("new-refresh").build()
        );

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .header("Authorization", "Bearer refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());

        verify(authService).refreshToken("refresh-token");
    }

    @Test
    void refreshShouldAcceptTokenFromBody() throws Exception {
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("refresh-token");

        when(authService.refreshToken("refresh-token")).thenReturn(
                LoginResponse.builder().accessToken("new-access").refreshToken("new-refresh").build()
        );

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(authService).refreshToken("refresh-token");
    }
}
