package com.igor.jwt_guard.domain.dto.token.response;

import com.igor.jwt_guard.domain.enums.UserRole;

import java.util.List;

public record TokenPayload(

        String subject,
        String userRole
) {
}
