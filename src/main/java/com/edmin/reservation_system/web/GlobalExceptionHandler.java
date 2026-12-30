package com.edmin.reservation_system.web;

import com.edmin.reservation_system.security.TokenRefreshException;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(Exception e) {
        log.error("Unhandled exception", e);
        ErrorResponseDto error = new ErrorResponseDto(
                "Internal server error",
                "An unexpected error occurred",
                LocalDateTime.now()
        );
        return ResponseEntity.status(500).body(error);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleEntityNotFound(EntityNotFoundException e) {
        ErrorResponseDto error = new ErrorResponseDto("Entity not found", e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(404).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException e) {
        String details = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        ErrorResponseDto error = new ErrorResponseDto("Validation failed", details, LocalDateTime.now());
        return ResponseEntity.status(400).body(error);
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            IllegalStateException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponseDto> handleBadRequest(Exception e) {
        ErrorResponseDto error = new ErrorResponseDto("Bad Request", e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(400).body(error);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDto> handleConflict(DataIntegrityViolationException e) {
        ErrorResponseDto error = new ErrorResponseDto("Conflict", "Data integrity violation", LocalDateTime.now());
        return ResponseEntity.status(409).body(error);
    }

    @ExceptionHandler({AuthenticationException.class, TokenRefreshException.class})
    public ResponseEntity<ErrorResponseDto> handleUnauthorized(Exception e) {
        ErrorResponseDto error = new ErrorResponseDto("Unauthorized", e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(401).body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccessDenied(AccessDeniedException e) {
        ErrorResponseDto error = new ErrorResponseDto("Forbidden", e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(403).body(error);
    }


}