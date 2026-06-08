package com.example.bai1.controller;

import com.example.bai1.dto.AuthResponse;
import com.example.bai1.dto.LoginRequest;
import com.example.bai1.dto.MessageResponse;
import com.example.bai1.dto.RefreshTokenRequest;
import com.example.bai1.model.Employee;
import com.example.bai1.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    public MessageResponse logout(@AuthenticationPrincipal Employee employee) {
        authService.logout(employee);
        return new MessageResponse("Logged out successfully");
    }
}
