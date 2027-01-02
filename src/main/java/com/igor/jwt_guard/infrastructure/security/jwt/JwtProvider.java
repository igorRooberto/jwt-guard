package com.igor.jwt_guard.infrastructure.security.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.api.exception.custom.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class JwtProvider {

    private static final String ISSUER = "JWT-GUARD";

    private final String accessTokenKey;
    private final String refreshTokenKey;
    private final Duration expiresAtAccessToken;
    private final Duration expiresAtRefreshToken;

    public JwtProvider(
            @Value("${spring.security.access.token.key}") String accessTokenKey,
            @Value("${spring.security.refresh.token.key}") String refreshTokenKey,
            @Value("${spring.security.access.token.expiration}") Duration expiresAtAccessToken,
            @Value("${spring.security.refresh.token.expiration}") Duration expiresAtRefreshToken) {
        this.accessTokenKey = accessTokenKey;
        this.refreshTokenKey = refreshTokenKey;
        this.expiresAtAccessToken = expiresAtAccessToken;
        this.expiresAtRefreshToken = expiresAtRefreshToken;
    }

    public String generateAccessToken(Long userId, UserRole userRole){
        return createToken(userId, userRole, accessTokenKey, Instant.now().plus(expiresAtAccessToken));
    }

    public String generateRefreshToken(Long userId, UserRole userRole){
        return createToken(userId, userRole, refreshTokenKey, Instant.now().plus(expiresAtRefreshToken));
    }

    public TokenPayload validateAccessToken(String accessToken){
        return parseToken(accessToken, accessTokenKey);
    }

    public TokenPayload validateRefreshToken(String refreshToken){
        return parseToken(refreshToken, refreshTokenKey);
    }

    private String createToken(Long userId, UserRole userRole, String secretKey, Instant expiresAt){
        try{
            Algorithm algorithm = Algorithm.HMAC256(secretKey);

            return JWT.create()
                    .withIssuer(ISSUER)
                    .withSubject(userId.toString())
                    .withClaim("role","ROLE_" + userRole.name())
                    .withExpiresAt(expiresAt)
                    .sign(algorithm);
        }
        catch (JWTCreationException ex) {
            throw new JWTCreationException("Error generating JWT token", ex);
        }
    }

    private TokenPayload parseToken(String token, String secretKey){
        try {
            Algorithm algorithm = Algorithm.HMAC256(secretKey);

            DecodedJWT decodedJWT = JWT.require(algorithm)
                    .withIssuer(ISSUER)
                    .build()
                    .verify(token);

            return new TokenPayload(decodedJWT.getSubject(), decodedJWT.getClaim("role").asString());
        } catch (JWTVerificationException e) {
            throw new UnauthorizedException("Invalid or expired JWT token", e);
        }
    }


}
