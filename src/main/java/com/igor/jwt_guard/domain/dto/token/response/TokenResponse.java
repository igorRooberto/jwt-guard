package com.igor.jwt_guard.domain.dto.token.response;

public record TokenResponse(

        String accessToken,
        String refreshToken
) {
}
