package com.igor.jwt_guard.api.exception.handler;

import com.igor.jwt_guard.api.exception.response.ErrorMessage;
import com.igor.jwt_guard.api.exception.response.FieldErrorMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
@Order(2)
public class ValidationHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorMessage> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest request){

        List<FieldErrorMessage> details = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> new FieldErrorMessage(f.getField(), f.getDefaultMessage())).toList();

        ErrorMessage errorMessage = ErrorMessage.builder()
                .timestamp(Instant.now())
                .status(400)
                .error("BAD_REQUEST")
                .message("Validation failed for one or more fields")
                .pathURI(request.getRequestURI())
                .details(details)
                .build();

        return ResponseEntity.status(400).body(errorMessage);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorMessage> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex, HttpServletRequest request){

        ErrorMessage errorMessage = ErrorMessage.builder()
                .timestamp(Instant.now())
                .status(400)
                .error("BAD_REQUEST")
                .message("Malformed JSON request or invalid field format")
                .pathURI(request.getRequestURI())
                .details(List.of())
                .build();

        return ResponseEntity.status(400).body(errorMessage);
    }
}
