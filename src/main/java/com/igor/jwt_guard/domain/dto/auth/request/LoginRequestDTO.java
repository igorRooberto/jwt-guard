package com.igor.jwt_guard.domain.dto.auth.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(

        @NotBlank(message = "The email is required")
        String email,

        @NotBlank(message = "The password is required")
        String password
) {
}
