package com.igor.jwt_guard.exception.handler;

import com.igor.jwt_guard.exception.custom.ConflictException;
import com.igor.jwt_guard.exception.response.ErrorMessage;
import com.igor.jwt_guard.exception.response.FieldErrorMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class ApplicationHandler {

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorMessage> handleConflict(ConflictException ex , HttpServletRequest request){
        ErrorMessage errorMessage = buildErrorMessage(
                409,
                "CONFLICT",
                ex.getMessage(),
                request.getRequestURI(),
                List.of()
                );

        return ResponseEntity.status(409).body(errorMessage);
    }

    private ErrorMessage buildErrorMessage(int status,
                                           String error,
                                           String message,
                                           String pathURI,
                                           List<FieldErrorMessage> details){
        return ErrorMessage.builder()
                .timestamp(Instant.now())
                .status(status)
                .error(error)
                .message(message)
                .pathURI(pathURI)
                .details(details)
                .build();
    }
}
