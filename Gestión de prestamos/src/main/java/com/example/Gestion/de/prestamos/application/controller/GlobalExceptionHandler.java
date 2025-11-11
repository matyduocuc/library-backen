package com.example.Gestion.de.prestamos.application.controller;

import com.example.Gestion.de.prestamos.application.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidation(
            MethodArgumentNotValidException ex, 
            HttpServletRequest request) {
        List<ErrorResponseDTO.FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> ErrorResponseDTO.FieldError.builder()
                        .field(err.getField())
                        .message(err.getDefaultMessage())
                        .build())
                .collect(Collectors.toList());

        ErrorResponseDTO error = ErrorResponseDTO.builder()
                .timestamp(Instant.now().atOffset(ZoneOffset.UTC)
                        .format(DateTimeFormatter.ISO_INSTANT))
                .path(request.getRequestURI())
                .code("VALIDATION_ERROR")
                .message("Error de validación en los datos de entrada")
                .fieldErrors(fieldErrors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDTO> handleIllegalState(
            IllegalStateException ex, 
            HttpServletRequest request) {
        String code = "DOMAIN_RULE_VIOLATION";
        HttpStatus status = HttpStatus.UNPROCESSABLE_ENTITY;
        
        // Detectar conflictos de stock
        if (ex.getMessage() != null && (ex.getMessage().contains("ya está prestado") 
                || ex.getMessage().contains("stock") || ex.getMessage().contains("disponible"))) {
            code = "CONFLICT";
            status = HttpStatus.CONFLICT;
        }
        
        ErrorResponseDTO error = ErrorResponseDTO.builder()
                .timestamp(Instant.now().atOffset(ZoneOffset.UTC)
                        .format(DateTimeFormatter.ISO_INSTANT))
                .path(request.getRequestURI())
                .code(code)
                .message(ex.getMessage())
                .build();

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleIllegalArg(
            IllegalArgumentException ex, 
            HttpServletRequest request) {
        ErrorResponseDTO error = ErrorResponseDTO.builder()
                .timestamp(Instant.now().atOffset(ZoneOffset.UTC)
                        .format(DateTimeFormatter.ISO_INSTANT))
                .path(request.getRequestURI())
                .code("VALIDATION_ERROR")
                .message(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponseDTO> handleRuntime(
            RuntimeException ex, 
            HttpServletRequest request) {
        String code = "INTERNAL_ERROR";
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        String message = ex.getMessage();
        if (message != null) {
            if (message.contains("no encontrado") || message.contains("no existe")) {
                code = "NOT_FOUND";
                status = HttpStatus.NOT_FOUND;
            } else if (message.contains("ya está") || message.contains("duplicado") || message.contains("ya existe")) {
                code = "CONFLICT";
                status = HttpStatus.CONFLICT;
            }
        }

        ErrorResponseDTO error = ErrorResponseDTO.builder()
                .timestamp(Instant.now().atOffset(ZoneOffset.UTC)
                        .format(DateTimeFormatter.ISO_INSTANT))
                .path(request.getRequestURI())
                .code(code)
                .message(message != null ? message : "Error interno del servidor")
                .build();

        return ResponseEntity.status(status).body(error);
    }
}
