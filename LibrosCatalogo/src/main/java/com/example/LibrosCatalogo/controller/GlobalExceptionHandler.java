package com.example.LibrosCatalogo.controller;

import com.example.LibrosCatalogo.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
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

/**
 * Manejador global de excepciones para respuestas de error estándar
 * Compatible con app Android LibreAI Users
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidation(
            MethodArgumentNotValidException ex, 
            HttpServletRequest request) {
        log.warn("Error de validación en {}: {}", request.getRequestURI(), ex.getMessage());
        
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

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponseDTO> handleRuntime(
            RuntimeException ex, 
            HttpServletRequest request) {
        log.error("Error en {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        
        String code = "INTERNAL_ERROR";
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        String message = ex.getMessage();
        if (message != null) {
            if (message.contains("no encontrado") || message.contains("no existe")) {
                code = "NOT_FOUND";
                status = HttpStatus.NOT_FOUND;
            } else if (message.contains("ya existe") || message.contains("duplicado") || 
                       message.contains("ISBN ya está")) {
                code = "CONFLICT";
                status = HttpStatus.CONFLICT;
            } else if (message.contains("no pertenece") || message.contains("inactivo")) {
                code = "DOMAIN_RULE_VIOLATION";
                status = HttpStatus.UNPROCESSABLE_ENTITY;
            } else if (message.contains("Error al comunicarse")) {
                code = "SERVICE_UNAVAILABLE";
                status = HttpStatus.SERVICE_UNAVAILABLE;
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

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleException(
            Exception ex, 
            HttpServletRequest request) {
        log.error("Error no manejado en {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        
        ErrorResponseDTO error = ErrorResponseDTO.builder()
                .timestamp(Instant.now().atOffset(ZoneOffset.UTC)
                        .format(DateTimeFormatter.ISO_INSTANT))
                .path(request.getRequestURI())
                .code("INTERNAL_ERROR")
                .message("Error interno del servidor")
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}

