package com.igor.jwt_guard.infrastructure.security.jwt;

import com.igor.jwt_guard.domain.entities.RefreshToken;
import com.igor.jwt_guard.domain.entities.User;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.infrastructure.persistence.repositories.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TokenManagerTest {

    private JwtProvider jwtProvider = mock(JwtProvider.class);
    private RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
    private TokenManager tokenManager = new TokenManager(jwtProvider, refreshTokenRepository, Duration.ofDays(7));

    private User user = User.builder()
            .id(1L)
            .userRole(UserRole.USER)
            .build();

    @BeforeEach
    void setUp() {
        when(jwtProvider.generateAccessToken(user.getId(), user.getUserRole())).thenReturn("access-token");
        when(jwtProvider.generateRefreshToken(user.getId(), user.getUserRole())).thenReturn("refresh-token");
    }

    @Test
    @DisplayName("Should return the generated token pair")
    void shouldReturnTokenPair() {
        //act
        TokenPair result = tokenManager.issueTokens(user);

        //assert
        assertEquals("access-token", result.accessToken());
        assertEquals("refresh-token", result.refreshToken());
    }

    @Test
    @DisplayName("Should save the hashed refresh token ")
    void shouldSaveHashedRefreshToken() {

        //act
        TokenPair result = tokenManager.issueTokens(user);

        //assert
        ArgumentCaptor<RefreshToken> refreshTokenArgumentCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(refreshTokenArgumentCaptor.capture());
        RefreshToken saved = refreshTokenArgumentCaptor.getValue();

        assertEquals(TokenHasher.hash("refresh-token"), saved.getRefreshTokenHash());
        assertSame(user, saved.getUser());
        assertFalse(saved.getExpiresAt().isAfter(Instant.now().plus(Duration.ofDays(7))));
    }

}