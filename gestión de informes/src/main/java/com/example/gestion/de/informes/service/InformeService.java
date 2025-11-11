package com.example.gestion.de.informes.service;

import com.example.gestion.de.informes.dto.SolicitudInformeDTO;
import com.example.gestion.de.informes.dto.RespuestaInformeDTO;
import org.springframework.core.io.Resource;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface InformeService {
    
    CompletableFuture<RespuestaInformeDTO> generarInformePrestamos(SolicitudInformeDTO solicitud, String usuario);
    
    CompletableFuture<RespuestaInformeDTO> generarInformeUsuarios(SolicitudInformeDTO solicitud, String usuario);
    
    CompletableFuture<RespuestaInformeDTO> generarInformeInventario(SolicitudInformeDTO solicitud, String usuario);
    
    CompletableFuture<RespuestaInformeDTO> generarInformeEstadisticas(SolicitudInformeDTO solicitud, String usuario);
    
    RespuestaInformeDTO obtenerEstadoInforme(Long id, String usuario);
    
    List<RespuestaInformeDTO> obtenerInformesPorUsuario(String usuario);
    
    Resource descargarInforme(Long id, String usuario);
    
    void eliminarInformesAntiguos(int dias);
    
    List<RespuestaInformeDTO> obtenerTodosInformes();
}