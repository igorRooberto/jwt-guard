package com.igor.jwt_guard.infrastructure.security.jwt;

public record TokenPair(String accessToken, String refreshToken) {
}
