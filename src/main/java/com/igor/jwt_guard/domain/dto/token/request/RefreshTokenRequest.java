package com.igor.jwt_guard.domain.dto.token.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(

        @NotBlank(message = "The refresh token is required")
        String refreshToken
) {
}
