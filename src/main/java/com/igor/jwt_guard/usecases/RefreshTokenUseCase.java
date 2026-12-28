package com.igor.jwt_guard.usecases;

import com.igor.jwt_guard.domain.dto.token.request.RefreshTokenRequest;
import com.igor.jwt_guard.domain.dto.token.response.TokenPayload;
import com.igor.jwt_guard.domain.dto.token.response.TokenResponse;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.infrastructure.filter.JwtTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenUseCase {

    private final JwtTokenService jwtTokenService;

    public TokenResponse execute(RefreshTokenRequest request){
        TokenPayload tokenPayload = jwtTokenService.validateRefreshToken(request.refreshToken());

        Long userId = Long.valueOf(tokenPayload.subject());
        UserRole userRole = UserRole.valueOf(tokenPayload.userRole().replace("ROLE_", ""));

        String accessToken = jwtTokenService.generateAccessToken(userId, userRole);
        String refreshToken = jwtTokenService.generateRefreshToken(userId, userRole);

        return new TokenResponse(accessToken, refreshToken);
    }
}
