package com.igor.jwt_guard.api.dto.auth.response;

public record TokenResponseDTO(

        String accessToken,
        String refreshToken
) {
}
