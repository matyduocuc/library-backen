package com.example.gestion.de.informes.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para representar un Informe en las respuestas de la API
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InformeDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private Long usuarioId;
    private String usuarioNombre;
    private String usuarioEmail;
    private Long prestamoId;
    private String prestamoEstado;
    private Long libroId;
    private String libroTitulo;
    private LocalDateTime fechaCreacion;
}

