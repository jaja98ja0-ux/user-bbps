package com.rupiksha.backend.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public class AuthDtos {
    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password,
            String role
    ) {}

    public record RefreshRequest(@NotBlank String refreshToken) {}

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresInSeconds,
            UserView user
    ) {}

    public record RegisterRequest(
            @Size(min = 3, max = 80) String username,
            @NotBlank @Size(min = 10, max = 20) String mobile,
            String email,
            @Size(max = 120) String fullName,
            @NotBlank @Size(min = 6, max = 100) String password,
            String role
    ) {}

    public record UserView(
            String id,
            String username,
            String mobile,
            String email,
            String fullName,
            String status,
            List<String> roles,
            Instant createdAt
    ) {}
}
