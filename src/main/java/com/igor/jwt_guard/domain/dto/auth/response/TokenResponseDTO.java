package com.igor.jwt_guard.domain.dto.auth.response;

public record TokenResponseDTO(

        String accessToken,
        String refreshToken
) {
}
