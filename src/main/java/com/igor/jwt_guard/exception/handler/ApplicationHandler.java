package com.igor.jwt_guard.exception.handler;

import com.igor.jwt_guard.exception.custom.ConflictException;
import com.igor.jwt_guard.exception.response.ErrorMessage;
import com.igor.jwt_guard.exception.response.FieldErrorMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
@Order(3)
public class ApplicationHandler {

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorMessage> handleConflict(ConflictException ex , HttpServletRequest request){

        ErrorMessage errorMessage = ErrorMessage.builder()
                .timestamp(Instant.now())
                .status(409)
                .error("CONFLICT")
                .message(ex.getMessage())
                .pathURI(request.getRequestURI())
                .details(List.of())
                .build();

        return ResponseEntity.status(409).body(errorMessage);
    }

}
