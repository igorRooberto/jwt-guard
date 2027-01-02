package com.igor.jwt_guard.api.exception.handler;

import com.igor.jwt_guard.api.exception.custom.ForbiddenException;
import com.igor.jwt_guard.api.exception.custom.UnauthorizedException;
import com.igor.jwt_guard.api.exception.response.ErrorMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.List;

@RestControllerAdvice
@Order(1)
public class SecurityHandler {

    @ExceptionHandler({UnauthorizedException.class, AuthenticationException.class})
    public ResponseEntity<ErrorMessage> handleUnauthorized(RuntimeException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;

        String message = (ex instanceof AuthenticationException)
                ? "Authentication required"
                : ex.getMessage();

        ErrorMessage error = ErrorMessage.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .pathURI(request.getRequestURI())
                .details(List.of())
                .build();

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler({ForbiddenException.class, AccessDeniedException.class})
    public ResponseEntity<ErrorMessage> handleForbidden(RuntimeException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.FORBIDDEN;

        String message = (ex instanceof AccessDeniedException)
                ? "You do not have permission to access this resource"
                : ex.getMessage();

        ErrorMessage error = ErrorMessage.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .pathURI(request.getRequestURI())
                .details(List.of())
                .build();

        return ResponseEntity.status(status).body(error);
    }
}
