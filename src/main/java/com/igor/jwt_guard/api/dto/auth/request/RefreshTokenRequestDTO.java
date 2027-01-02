package com.igor.jwt_guard.api.dto.auth.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequestDTO(

        @NotBlank(message = "The refresh token is required")
        String refreshToken
) {
}
