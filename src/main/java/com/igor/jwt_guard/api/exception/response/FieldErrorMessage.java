package com.igor.jwt_guard.api.exception.response;

public record FieldErrorMessage(

        String fieldName,
        String message
) {
}
