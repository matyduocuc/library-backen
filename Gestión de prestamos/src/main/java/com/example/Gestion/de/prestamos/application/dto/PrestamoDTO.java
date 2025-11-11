package com.example.Gestion.de.prestamos.application.dto;

import com.example.Gestion.de.prestamos.util.UuidConverter;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrestamoDTO {
    private String id; // UUID String

    @NotNull
    private String usuarioId; // UUID String

    @NotNull
    private String libroId; // UUID String

    private String fechaPrestamo; // ISO-8601 (yyyy-MM-dd)
    @Deprecated
    private LocalDate fechaPrestamoOld; // Mantener para compatibilidad

    private String fechaVencimiento; // ISO-8601 (yyyy-MM-dd)
    @Deprecated
    private LocalDate fechaVencimientoOld; // Mantener para compatibilidad

    private String fechaDevolucion; // ISO-8601 (yyyy-MM-dd) o null
    @Deprecated
    private LocalDate fechaDevolucionOld; // Mantener para compatibilidad

    private String estado; // pendiente, activo, vencido, devuelto (minúsculas)

    @Min(0)
    private Integer renovaciones;

    private String observaciones;
    
    // Métodos helper para establecer IDs desde Long
    public void setIdFromLong(Long id) {
        this.id = UuidConverter.longToUuidString(id);
    }
    
    public void setUsuarioIdFromLong(Long usuarioId) {
        this.usuarioId = UuidConverter.longToUuidString(usuarioId);
    }
    
    public void setLibroIdFromLong(Long libroId) {
        this.libroId = UuidConverter.longToUuidString(libroId);
    }
    
    // Métodos helper para establecer fechas desde LocalDate
    public void setFechaPrestamoFromLocalDate(LocalDate fecha) {
        if (fecha != null) {
            this.fechaPrestamo = fecha.format(DateTimeFormatter.ISO_LOCAL_DATE);
            this.fechaPrestamoOld = fecha; // Mantener para compatibilidad
        }
    }
    
    public void setFechaVencimientoFromLocalDate(LocalDate fecha) {
        if (fecha != null) {
            this.fechaVencimiento = fecha.format(DateTimeFormatter.ISO_LOCAL_DATE);
            this.fechaVencimientoOld = fecha; // Mantener para compatibilidad
        }
    }
    
    public void setFechaDevolucionFromLocalDate(LocalDate fecha) {
        if (fecha != null) {
            this.fechaDevolucion = fecha.format(DateTimeFormatter.ISO_LOCAL_DATE);
            this.fechaDevolucionOld = fecha; // Mantener para compatibilidad
        }
    }
}
