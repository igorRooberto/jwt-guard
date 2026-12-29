package com.igor.jwt_guard.usecases;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.igor.jwt_guard.domain.dto.auth.request.RefreshTokenRequestDTO;
import com.igor.jwt_guard.infrastructure.jwt.TokenPayload;
import com.igor.jwt_guard.domain.dto.auth.response.TokenResponseDTO;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.exception.custom.UnauthorizedException;
import com.igor.jwt_guard.infrastructure.jwt.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RefreshTokenUseCaseTest {

    private JwtTokenService jwtTokenService;
    private RefreshTokenUseCase refreshTokenUseCase;
    private RefreshTokenRequestDTO refreshTokenRequestDTO;

    @BeforeEach
    void setUp() {
        jwtTokenService = mock(JwtTokenService.class);
        refreshTokenUseCase = new RefreshTokenUseCase(jwtTokenService);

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

        when(jwtTokenService.validateRefreshToken(refreshTokenRequestDTO.refreshToken())).thenReturn(tokenPayload);
        when(jwtTokenService.generateAccessToken(userId, userRole)).thenReturn(newAccessToken);
        when(jwtTokenService.generateRefreshToken(userId, userRole)).thenReturn(newRefreshToken);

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

        when(jwtTokenService.validateRefreshToken(refreshTokenRequestDTO.refreshToken()))
                .thenThrow(expected);

        // act
        UnauthorizedException exception = assertThrows(UnauthorizedException.class,
                () -> refreshTokenUseCase.execute(refreshTokenRequestDTO));

        // assert
        assertSame(expected, exception);
    }
}