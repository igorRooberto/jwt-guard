package com.igor.jwt_guard.infrastructure.security.jwt;

public record TokenPayload(

        String subject,
        String userRole
) {
}
