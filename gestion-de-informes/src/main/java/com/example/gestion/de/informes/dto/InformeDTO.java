package com.example.gestion.de.informes.dto;

import com.example.gestion.de.informes.util.UuidConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * DTO para representar un Informe en las respuestas de la API
 * Compatible con app Android LibreAI Users
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InformeDTO {
    private String id; // UUID String
    private String titulo;
    private String descripcion;
    private String usuarioId; // UUID String
    private String usuarioNombre;
    private String usuarioEmail;
    private String prestamoId; // UUID String
    private String prestamoEstado;
    private String libroId; // UUID String
    private String libroTitulo;
    private String fechaCreacion; // ISO-8601 UTC
    @Deprecated
    private LocalDateTime fechaCreacionOld; // Mantener para compatibilidad
    
    // Métodos helper para establecer IDs desde Long
    public void setIdFromLong(Long id) {
        this.id = UuidConverter.longToUuidString(id);
    }
    
    public void setUsuarioIdFromLong(Long usuarioId) {
        this.usuarioId = usuarioId != null ? UuidConverter.longToUuidString(usuarioId) : null;
    }
    
    public void setPrestamoIdFromLong(Long prestamoId) {
        this.prestamoId = prestamoId != null ? UuidConverter.longToUuidString(prestamoId) : null;
    }
    
    public void setLibroIdFromLong(Long libroId) {
        this.libroId = libroId != null ? UuidConverter.longToUuidString(libroId) : null;
    }
    
    // Método helper para establecer fecha desde LocalDateTime
    public void setFechaCreacionFromLocalDateTime(LocalDateTime fecha) {
        if (fecha != null) {
            this.fechaCreacion = fecha.atOffset(ZoneOffset.UTC)
                    .format(DateTimeFormatter.ISO_INSTANT);
            this.fechaCreacionOld = fecha; // Mantener para compatibilidad
        }
    }
}

