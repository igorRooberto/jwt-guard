package com.igor.jwt_guard.usecases;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.igor.jwt_guard.domain.dto.token.request.RefreshTokenRequest;
import com.igor.jwt_guard.domain.dto.token.response.TokenPayload;
import com.igor.jwt_guard.domain.dto.token.response.TokenResponse;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.exception.custom.UnauthorizedException;
import com.igor.jwt_guard.infrastructure.filter.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RefreshTokenUseCaseTest {

    private JwtTokenService jwtTokenService;
    private RefreshTokenUseCase refreshTokenUseCase;
    private RefreshTokenRequest refreshTokenRequest;

    @BeforeEach
    void setUp() {
        jwtTokenService = mock(JwtTokenService.class);
        refreshTokenUseCase = new RefreshTokenUseCase(jwtTokenService);

        refreshTokenRequest = new RefreshTokenRequest("REFRESH-TOKEN");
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

        when(jwtTokenService.validateRefreshToken(refreshTokenRequest.refreshToken())).thenReturn(tokenPayload);
        when(jwtTokenService.generateAccessToken(userId, userRole)).thenReturn(newAccessToken);
        when(jwtTokenService.generateRefreshToken(userId, userRole)).thenReturn(newRefreshToken);

        //act
        TokenResponse tokenResponse = refreshTokenUseCase.execute(refreshTokenRequest);

        //assert
        assertNotNull(tokenResponse);
        assertEquals(newAccessToken, tokenResponse.accessToken());
        assertEquals(newRefreshToken, tokenResponse.refreshToken());
    }

    @Test
    @DisplayName("Should throw Unauthorized exception When Refresh Token is invalid")
    void shouldThrowUnauthorizedExceptionWhenRefreshTokenIsInvalid(){
        UnauthorizedException expected = new UnauthorizedException(
                "Invalid or expired JWT token",
                new JWTVerificationException("invalid token"));

        when(jwtTokenService.validateRefreshToken(refreshTokenRequest.refreshToken()))
                .thenThrow(expected);

        // act
        UnauthorizedException exception = assertThrows(UnauthorizedException.class,
                () -> refreshTokenUseCase.execute(refreshTokenRequest));

        // assert
        assertSame(expected, exception);
    }
}