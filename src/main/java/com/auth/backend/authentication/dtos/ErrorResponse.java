package com.auth.backend.authentication.dtos;

import org.springframework.http.HttpStatus;

public record ErrorResponse(
        String massage,
        HttpStatus status
) {
}
