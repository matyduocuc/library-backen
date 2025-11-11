package com.example.gestion.de.informes.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "informes")
public class Informe {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "titulo", nullable = false, length = 255)
    private String titulo;
    
    @Column(name = "tipo", nullable = false, length = 50)
    private String tipo; // PRESTAMOS, USUARIOS, INVENTARIO, ESTADISTICAS
    
    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;
    
    @Column(name = "formato", nullable = false, length = 20)
    private String formato; // PDF, EXCEL, CSV
    
    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "PENDIENTE"; // PENDIENTE, GENERANDO, COMPLETADO, ERROR
    
    @Column(name = "fecha_solicitud")
    private LocalDateTime fechaSolicitud;
    
    @Column(name = "fecha_completado")
    private LocalDateTime fechaCompletado;
    
    @Column(name = "usuario_solicitante", length = 100)
    private String usuarioSolicitante;
    
    @Column(name = "ruta_archivo", length = 500)
    private String rutaArchivo;
    
    @Column(name = "parametros", columnDefinition = "JSON")
    private String parametros;
    
    @Column(name = "error", columnDefinition = "TEXT")
    private String error;
    
    @PrePersist
    protected void onCreate() {
        fechaSolicitud = LocalDateTime.now();
    }
}