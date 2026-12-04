package com.example.auth.controller;

import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.LoginResponse;
import com.example.auth.dto.SigninRequest;
import com.example.auth.dto.SigninResponse;
import com.example.auth.exception.InvalidCredentialsException;
import com.example.auth.exception.UserAlreadyExistsException;
import com.example.auth.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void signin_validRequest_returns201() throws Exception {
        when(userService.signin(any(SigninRequest.class)))
                .thenReturn(new SigninResponse(1L, "john_doe", Instant.parse("2026-01-01T00:00:00Z"),
                        "User created successfully"));

        mockMvc.perform(post("/rest/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"john_doe","password":"secret123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("john_doe"))
                .andExpect(jsonPath("$.message").value("User created successfully"));
    }

    @Test
    void signin_invalidInput_returns400() throws Exception {
        mockMvc.perform(post("/rest/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"","password":"1"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.username").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void signin_duplicateUsername_returns409() throws Exception {
        when(userService.signin(any(SigninRequest.class)))
                .thenThrow(new UserAlreadyExistsException("john_doe"));

        mockMvc.perform(post("/rest/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"john_doe","password":"secret123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("username 'john_doe' already exists"));
    }

    @Test
    void login_validCredentials_returns200() throws Exception {
        when(userService.login(any(LoginRequest.class)))
                .thenReturn(new LoginResponse(1L, "john_doe", "Login successful"));

        mockMvc.perform(post("/rest/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"john_doe","password":"secret123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("john_doe"))
                .andExpect(jsonPath("$.message").value("Login successful"));
    }

    @Test
    void login_invalidCredentials_returns401() throws Exception {
        when(userService.login(any(LoginRequest.class)))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/rest/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"john_doe","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("invalid username or password"));
    }
}
