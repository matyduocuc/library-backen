package com.example.gestion.de.informes.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ErrorResponseDTO {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    
    public ErrorResponseDTO() {
        this.timestamp = LocalDateTime.now();
    }
}