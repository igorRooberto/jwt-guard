package com.igor.jwt_guard.usecases;

import com.igor.jwt_guard.domain.dto.auth.request.RefreshTokenRequestDTO;
import com.igor.jwt_guard.infrastructure.jwt.TokenPayload;
import com.igor.jwt_guard.domain.dto.auth.response.TokenResponseDTO;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.infrastructure.jwt.JwtTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenUseCase {

    private final JwtTokenService jwtTokenService;

    public TokenResponseDTO execute(RefreshTokenRequestDTO request){
        TokenPayload tokenPayload = jwtTokenService.validateRefreshToken(request.refreshToken());

        Long userId = Long.valueOf(tokenPayload.subject());
        UserRole userRole = UserRole.valueOf(tokenPayload.userRole().replace("ROLE_", ""));

        String accessToken = jwtTokenService.generateAccessToken(userId, userRole);
        String refreshToken = jwtTokenService.generateRefreshToken(userId, userRole);

        return new TokenResponseDTO(accessToken, refreshToken);
    }
}
