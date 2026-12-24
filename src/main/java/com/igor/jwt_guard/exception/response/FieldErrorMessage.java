package com.igor.jwt_guard.exception.response;

public record FieldErrorMessage(

        String fieldName,
        String message
) {
}
