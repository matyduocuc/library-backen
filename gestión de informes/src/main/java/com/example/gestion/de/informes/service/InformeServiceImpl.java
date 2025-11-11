package com.example.gestion.de.informes.service;

import com.example.gestion.de.informes.dto.SolicitudInformeDTO;
import com.example.gestion.de.informes.dto.RespuestaInformeDTO;
import com.example.gestion.de.informes.entity.Informe;
import com.example.gestion.de.informes.repository.InformeRepository;
import com.example.gestion.de.informes.util.GeneradorReportes;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InformeServiceImpl implements InformeService {
    
    private final InformeRepository informeRepository;
    private final ModelMapper modelMapper;
    private final ObjectMapper objectMapper;
    private final GeneradorReportes generadorReportes;
    
    @Async
    @Override
    @Transactional
    public CompletableFuture<RespuestaInformeDTO> generarInformePrestamos(SolicitudInformeDTO solicitud, String usuario) {
        return CompletableFuture.supplyAsync(() -> {
            Informe informe = crearInforme("Reporte de Préstamos", "PRESTAMOS", solicitud, usuario);
            try {
                generadorReportes.generarReportePrestamos(informe, solicitud);
                informe.setEstado("COMPLETADO");
                informe.setFechaCompletado(LocalDateTime.now());
            } catch (Exception e) {
                informe.setEstado("ERROR");
                informe.setError("Error generando reporte: " + e.getMessage());
                log.error("Error generando reporte de préstamos", e);
            }
            return convertirADTO(informeRepository.save(informe));
        });
    }
    
    @Async
    @Override
    @Transactional
    public CompletableFuture<RespuestaInformeDTO> generarInformeUsuarios(SolicitudInformeDTO solicitud, String usuario) {
        return CompletableFuture.supplyAsync(() -> {
            Informe informe = crearInforme("Reporte de Usuarios", "USUARIOS", solicitud, usuario);
            try {
                generadorReportes.generarReporteUsuarios(informe, solicitud);
                informe.setEstado("COMPLETADO");
                informe.setFechaCompletado(LocalDateTime.now());
            } catch (Exception e) {
                informe.setEstado("ERROR");
                informe.setError("Error generando reporte: " + e.getMessage());
                log.error("Error generando reporte de usuarios", e);
            }
            return convertirADTO(informeRepository.save(informe));
        });
    }
    
    @Async
    @Override
    @Transactional
    public CompletableFuture<RespuestaInformeDTO> generarInformeInventario(SolicitudInformeDTO solicitud, String usuario) {
        return CompletableFuture.supplyAsync(() -> {
            Informe informe = crearInforme("Reporte de Inventario", "INVENTARIO", solicitud, usuario);
            try {
                generadorReportes.generarReporteInventario(informe, solicitud);
                informe.setEstado("COMPLETADO");
                informe.setFechaCompletado(LocalDateTime.now());
            } catch (Exception e) {
                informe.setEstado("ERROR");
                informe.setError("Error generando reporte: " + e.getMessage());
                log.error("Error generando reporte de inventario", e);
            }
            return convertirADTO(informeRepository.save(informe));
        });
    }
    
    @Async
    @Override
    @Transactional
    public CompletableFuture<RespuestaInformeDTO> generarInformeEstadisticas(SolicitudInformeDTO solicitud, String usuario) {
        return CompletableFuture.supplyAsync(() -> {
            Informe informe = crearInforme("Reporte Estadístico", "ESTADISTICAS", solicitud, usuario);
            try {
                generadorReportes.generarReporteEstadisticas(informe, solicitud);
                informe.setEstado("COMPLETADO");
                informe.setFechaCompletado(LocalDateTime.now());
            } catch (Exception e) {
                informe.setEstado("ERROR");
                informe.setError("Error generando reporte: " + e.getMessage());
                log.error("Error generando reporte estadístico", e);
            }
            return convertirADTO(informeRepository.save(informe));
        });
    }
    
    private Informe crearInforme(String titulo, String tipo, SolicitudInformeDTO solicitud, String usuario) {
        Informe informe = new Informe();
        informe.setTitulo(titulo);
        informe.setTipo(tipo);
        informe.setFormato(solicitud.getFormato().toUpperCase());
        informe.setEstado("GENERANDO");
        informe.setUsuarioSolicitante(usuario);
        informe.setDescripcion("Informe generado automáticamente");
        
        try {
            informe.setParametros(objectMapper.writeValueAsString(solicitud));
        } catch (JsonProcessingException e) {
            log.warn("No se pudieron serializar los parámetros del informe");
        }
        
        return informeRepository.save(informe);
    }
    
    private RespuestaInformeDTO convertirADTO(Informe informe) {
        RespuestaInformeDTO dto = modelMapper.map(informe, RespuestaInformeDTO.class);
        if ("COMPLETADO".equals(informe.getEstado()) && informe.getRutaArchivo() != null) {
            dto.setUrlDescarga("/api/informes/" + informe.getId() + "/descargar");
        }
        return dto;
    }
    
    @Override
    @Transactional(readOnly = true)
    public RespuestaInformeDTO obtenerEstadoInforme(Long id, String usuario) {
        Informe informe = informeRepository.findByIdAndUsuarioSolicitante(id, usuario)
            .orElseThrow(() -> new RuntimeException("Informe no encontrado"));
        return convertirADTO(informe);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<RespuestaInformeDTO> obtenerInformesPorUsuario(String usuario) {
        return informeRepository.findByUsuarioSolicitante(usuario).stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<RespuestaInformeDTO> obtenerTodosInformes() {
        return informeRepository.findAll().stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public Resource descargarInforme(Long id, String usuario) {
        // Implementación de descarga
        return null;
    }
    
    @Override
    @Transactional
    public void eliminarInformesAntiguos(int dias) {
        LocalDateTime fechaLimite = LocalDateTime.now().minusDays(dias);
        List<Informe> informesAntiguos = informeRepository.findInformesAntiguos(fechaLimite);
        informeRepository.deleteAll(informesAntiguos);
        log.info("Eliminados {} informes antiguos", informesAntiguos.size());
    }
}