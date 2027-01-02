package com.igor.jwt_guard.application.usecases;

import com.igor.jwt_guard.api.dto.auth.request.RefreshTokenRequestDTO;
import com.igor.jwt_guard.infrastructure.security.jwt.TokenPayload;
import com.igor.jwt_guard.api.dto.auth.response.TokenResponseDTO;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.infrastructure.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenUseCase {

    private final JwtProvider jwtProvider;

    public TokenResponseDTO execute(RefreshTokenRequestDTO request){
        TokenPayload tokenPayload = jwtProvider.validateRefreshToken(request.refreshToken());

        Long userId = Long.valueOf(tokenPayload.subject());
        UserRole userRole = UserRole.valueOf(tokenPayload.userRole().replace("ROLE_", ""));

        String accessToken = jwtProvider.generateAccessToken(userId, userRole);
        String refreshToken = jwtProvider.generateRefreshToken(userId, userRole);

        return new TokenResponseDTO(accessToken, refreshToken);
    }
}
