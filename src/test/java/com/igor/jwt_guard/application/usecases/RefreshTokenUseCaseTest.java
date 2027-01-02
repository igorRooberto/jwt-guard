package com.igor.jwt_guard.application.usecases;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.igor.jwt_guard.application.usecases.RefreshTokenUseCase;
import com.igor.jwt_guard.api.dto.auth.request.RefreshTokenRequestDTO;
import com.igor.jwt_guard.infrastructure.security.jwt.TokenPayload;
import com.igor.jwt_guard.api.dto.auth.response.TokenResponseDTO;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.api.exception.custom.UnauthorizedException;
import com.igor.jwt_guard.infrastructure.security.jwt.JwtProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RefreshTokenUseCaseTest {

    private JwtProvider jwtProvider;
    private RefreshTokenUseCase refreshTokenUseCase;
    private RefreshTokenRequestDTO refreshTokenRequestDTO;

    @BeforeEach
    void setUp() {
        jwtProvider = mock(JwtProvider.class);
        refreshTokenUseCase = new RefreshTokenUseCase(jwtProvider);

        refreshTokenRequestDTO = new RefreshTokenRequestDTO("REFRESH-TOKEN");
    }

    @Test
    @DisplayName("should return tokens successfully")
    void shouldReturnTokensSuccessfully(){
        //arrange
        String newAccessToken = "ACCESS-TOKEN";
        String newRefreshToken = "REFRESH-TOKEN";
        TokenPayload tokenPayload = new TokenPayload("1", "USER");
        Long userId = Long.valueOf(tokenPayload.subject());
        UserRole userRole = UserRole.valueOf(tokenPayload.userRole());

        when(jwtProvider.validateRefreshToken(refreshTokenRequestDTO.refreshToken())).thenReturn(tokenPayload);
        when(jwtProvider.generateAccessToken(userId, userRole)).thenReturn(newAccessToken);
        when(jwtProvider.generateRefreshToken(userId, userRole)).thenReturn(newRefreshToken);

        //act
        TokenResponseDTO tokenResponseDTO = refreshTokenUseCase.execute(refreshTokenRequestDTO);

        //assert
        assertNotNull(tokenResponseDTO);
        assertEquals(newAccessToken, tokenResponseDTO.accessToken());
        assertEquals(newRefreshToken, tokenResponseDTO.refreshToken());
    }

    @Test
    @DisplayName("Should throw Unauthorized exception When Refresh Token is invalid")
    void shouldThrowUnauthorizedExceptionWhenRefreshTokenIsInvalid(){
        UnauthorizedException expected = new UnauthorizedException(
                "Invalid or expired JWT token",
                new JWTVerificationException("invalid token"));

        when(jwtProvider.validateRefreshToken(refreshTokenRequestDTO.refreshToken()))
                .thenThrow(expected);

        // act
        UnauthorizedException exception = assertThrows(UnauthorizedException.class,
                () -> refreshTokenUseCase.execute(refreshTokenRequestDTO));

        // assert
        assertSame(expected, exception);
    }
}