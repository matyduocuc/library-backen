package com.example.gestion.de.informes.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class SolicitudInformeDTO {
    
    @NotNull(message = "El tipo de informe es requerido")
    private String tipoInforme;
    
    @NotNull(message = "El formato es requerido")
    private String formato;
    
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String filtroUsuario;
    private String filtroCategoria;
    private String parametrosAdicionales;
    
    public boolean tieneFechas() {
        return fechaInicio != null && fechaFin != null;
    }
}