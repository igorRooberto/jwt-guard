package com.igor.jwt_guard.api.exception.response;

import lombok.Builder;

import java.time.Instant;
import java.util.List;

@Builder
public record ErrorMessage(

        Instant timestamp,
        int status,
        String error,
        String message,
        String pathURI,
        List<FieldErrorMessage> details
) {
}
