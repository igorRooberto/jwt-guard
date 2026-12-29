package com.igor.jwt_guard.infrastructure.jwt;

public record TokenPayload(

        String subject,
        String userRole
) {
}
