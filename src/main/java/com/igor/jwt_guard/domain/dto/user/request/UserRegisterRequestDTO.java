package com.igor.jwt_guard.domain.dto.user.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRegisterRequestDTO(

        @NotBlank(message = "The name is required")
        @Size(min = 2, max = 255, message = "The name must be between 2 and 255 characters")
        String name,

        @NotBlank(message = "The email is required")
        @Email(
                regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                message = "Invalid email format"
        )
        @Size(max = 255, message = "The email must not exceed 255 characters")
        String email,

        @NotBlank(message = "The password is required")
        @Size(min = 8, max = 72, message = "The password must be between 8 and 72 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&.#_-])[A-Za-z\\d@$!%*?&.#_-]+$",
                message = "The password must contain at least one uppercase letter, one lowercase letter, one number, and one special character"
        )
        String password
) {
}
