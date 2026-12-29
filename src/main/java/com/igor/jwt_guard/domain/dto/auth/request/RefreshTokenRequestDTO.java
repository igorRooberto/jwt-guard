package com.igor.jwt_guard.domain.dto.auth.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequestDTO(

        @NotBlank(message = "The refresh token is required")
        String refreshToken
) {
}
