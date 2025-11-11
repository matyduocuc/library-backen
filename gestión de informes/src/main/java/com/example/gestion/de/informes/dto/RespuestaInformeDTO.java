package com.example.gestion.de.informes.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RespuestaInformeDTO {
    private Long id;
    private String titulo;
    private String tipo;
    private String formato;
    private String estado;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaCompletado;
    private String usuarioSolicitante;
    private String urlDescarga;
    private String mensaje;
}