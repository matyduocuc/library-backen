package com.example.gestion.de.informes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para representar un Libro desde el microservicio de Libros
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibroDTO {
    private Long id;
    private String titulo;
    private String isbn;
    private String descripcion;
    private Integer anio;
    private String editorial;
    private String portadaUrl;
    private Integer stock;
    private Integer disponibles;
    private Boolean activo;
}

