package com.igor.jwt_guard.infrastructure.jwt;

import com.igor.jwt_guard.infrastructure.security.jwt.TokenPayload;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.infrastructure.security.jwt.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class JwtProviderTest {

    private JwtProvider jwtProvider;

    @BeforeEach
    void setUp() {
        jwtProvider = new JwtProvider(
                "accessTokenKey",
                "refreshTokenKey",
                Duration.of(15, ChronoUnit.MINUTES),
                Duration.ofDays(7)
                );
    }

    @Test
    @DisplayName("Should generate and validate access token with correct payload")
    void shouldGenerateAndValidateAccessTokenWithCorrectPayload() {
        String token = jwtProvider.generateAccessToken(10L, UserRole.ADMIN);

        TokenPayload payload = jwtProvider.validateAccessToken(token);

        assertEquals("10", payload.subject());
        assertEquals("ROLE_ADMIN", payload.userRole());
    }

    @Test
    @DisplayName("Should generate and validate refresh token with correct payload")
    void shouldGenerateAndValidateRefreshTokenWithCorrectPayload() {
        String refreshToken = jwtProvider.generateRefreshToken(10L, UserRole.USER);

        TokenPayload payload = jwtProvider.validateRefreshToken(refreshToken);

        assertEquals("10", payload.subject());
        assertEquals("ROLE_USER", payload.userRole());
    }
}