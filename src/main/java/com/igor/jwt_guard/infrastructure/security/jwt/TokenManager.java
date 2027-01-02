package com.igor.jwt_guard.infrastructure.security.jwt;

import com.igor.jwt_guard.domain.entities.RefreshToken;
import com.igor.jwt_guard.domain.entities.User;
import com.igor.jwt_guard.infrastructure.persistence.repositories.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class TokenManager {

    private final JwtProvider jwtProvider;
    private final RefreshTokenRepository refreshTokenRepository;
    private final Duration expiresAtRefreshToken;

    public TokenManager(JwtProvider jwtProvider,
                        RefreshTokenRepository refreshTokenRepository,
                        @Value("${spring.security.refresh.token.expiration}") Duration expiresAtRefreshToken) {
        this.jwtProvider = jwtProvider;
        this.refreshTokenRepository = refreshTokenRepository;
        this.expiresAtRefreshToken = expiresAtRefreshToken;
    }

    public TokenPair issueTokens(User user){
        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getUserRole());
        String refreshToken = jwtProvider.generateRefreshToken(user.getId(), user.getUserRole());

        String refreshTokenHash = TokenHasher.hash(refreshToken);

        RefreshToken entity = RefreshToken.builder()
                .refreshTokenHash(refreshTokenHash)
                .user(user)
                .expiresAt(Instant.now().plus(expiresAtRefreshToken))
                .build();

        refreshTokenRepository.save(entity);

        return new TokenPair(accessToken, refreshToken);
    }
}
