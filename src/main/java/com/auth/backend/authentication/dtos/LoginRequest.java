package com.auth.backend.authentication.dtos;

public record LoginRequest(
        String username,
        String password
) {
}
