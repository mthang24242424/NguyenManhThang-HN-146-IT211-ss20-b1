package com.example.bai1.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken
) {
}
