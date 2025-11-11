package com.example.gestion.de.informes.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "estadisticas")
public class Estadistica {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "categoria", nullable = false, length = 50)
    private String categoria; // PRESTAMOS, USUARIOS, LIBROS, MULTAS
    
    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo; // DIARIA, SEMANAL, MENSUAL, ANUAL
    
    @Column(name = "fecha_estadistica", nullable = false)
    private LocalDate fechaEstadistica;
    
    @Column(name = "datos", columnDefinition = "JSON")
    private String datos;
    
    @Column(name = "fecha_calculo", nullable = false)
    private LocalDateTime fechaCalculo;
    
    @PrePersist
    protected void onCreate() {
        fechaCalculo = LocalDateTime.now();
    }
}