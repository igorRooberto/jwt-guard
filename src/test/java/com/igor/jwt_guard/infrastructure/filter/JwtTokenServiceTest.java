package com.igor.jwt_guard.infrastructure.filter;

import com.igor.jwt_guard.infrastructure.jwt.TokenPayload;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.infrastructure.jwt.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenServiceTest {

    private JwtTokenService jwtTokenService;

    @BeforeEach
    void setUp() {
        jwtTokenService = new JwtTokenService(
                "accessTokenKey",
                "refreshTokenKey");
    }

    @Test
    @DisplayName("Should generate and validate access token with correct payload")
    void shouldGenerateAndValidateAccessTokenWithCorrectPayload() {
        String token = jwtTokenService.generateAccessToken(10L, UserRole.ADMIN);

        TokenPayload payload = jwtTokenService.validateAccessToken(token);

        assertEquals("10", payload.subject());
        assertEquals("ROLE_ADMIN", payload.userRole());
    }

    @Test
    @DisplayName("Should generate and validate refresh token with correct payload")
    void shouldGenerateAndValidateRefreshTokenWithCorrectPayload() {
        String refreshToken = jwtTokenService.generateRefreshToken(10L, UserRole.USER);

        TokenPayload payload = jwtTokenService.validateRefreshToken(refreshToken);

        assertEquals("10", payload.subject());
        assertEquals("ROLE_USER", payload.userRole());
    }
}