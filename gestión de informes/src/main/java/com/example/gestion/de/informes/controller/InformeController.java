package com.example.gestion.de.informes.controller;

import com.example.gestion.de.informes.dto.SolicitudInformeDTO;
import com.example.gestion.de.informes.dto.RespuestaInformeDTO;
import com.example.gestion.de.informes.service.InformeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/informes")
@RequiredArgsConstructor
@Tag(name = "Gestión de Informes", description = "API para generación y gestión de informes del sistema")
public class InformeController {
    
    private final InformeService informeService;
    
    @PostMapping("/prestamos")
    @Operation(summary = "Generar informe de préstamos")
    public CompletableFuture<ResponseEntity<RespuestaInformeDTO>> generarInformePrestamos(
            @Valid @RequestBody SolicitudInformeDTO solicitud,
            Authentication authentication) {
        String usuario = authentication.getName();
        return informeService.generarInformePrestamos(solicitud, usuario)
            .thenApply(ResponseEntity::ok);
    }
    
    @PostMapping("/usuarios")
    @Operation(summary = "Generar informe de usuarios")
    public CompletableFuture<ResponseEntity<RespuestaInformeDTO>> generarInformeUsuarios(
            @Valid @RequestBody SolicitudInformeDTO solicitud,
            Authentication authentication) {
        String usuario = authentication.getName();
        return informeService.generarInformeUsuarios(solicitud, usuario)
            .thenApply(ResponseEntity::ok);
    }
    
    @PostMapping("/inventario")
    @Operation(summary = "Generar informe de inventario")
    public CompletableFuture<ResponseEntity<RespuestaInformeDTO>> generarInformeInventario(
            @Valid @RequestBody SolicitudInformeDTO solicitud,
            Authentication authentication) {
        String usuario = authentication.getName();
        return informeService.generarInformeInventario(solicitud, usuario)
            .thenApply(ResponseEntity::ok);
    }
    
    @PostMapping("/estadisticas")
    @Operation(summary = "Generar informe estadístico")
    public CompletableFuture<ResponseEntity<RespuestaInformeDTO>> generarInformeEstadisticas(
            @Valid @RequestBody SolicitudInformeDTO solicitud,
            Authentication authentication) {
        String usuario = authentication.getName();
        return informeService.generarInformeEstadisticas(solicitud, usuario)
            .thenApply(ResponseEntity::ok);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Obtener estado de un informe")
    public ResponseEntity<RespuestaInformeDTO> obtenerEstadoInforme(
            @PathVariable Long id,
            Authentication authentication) {
        String usuario = authentication.getName();
        return ResponseEntity.ok(informeService.obtenerEstadoInforme(id, usuario));
    }
    
    @GetMapping("/mis-informes")
    @Operation(summary = "Obtener informes del usuario actual")
    public ResponseEntity<List<RespuestaInformeDTO>> obtenerMisInformes(Authentication authentication) {
        String usuario = authentication.getName();
        return ResponseEntity.ok(informeService.obtenerInformesPorUsuario(usuario));
    }
    
    @GetMapping
    @Operation(summary = "Obtener todos los informes (admin)")
    public ResponseEntity<List<RespuestaInformeDTO>> obtenerTodosInformes() {
        return ResponseEntity.ok(informeService.obtenerTodosInformes());
    }
    
    @GetMapping("/{id}/descargar")
    @Operation(summary = "Descargar informe generado")
    public ResponseEntity<Resource> descargarInforme(
            @PathVariable Long id,
            Authentication authentication) {
        String usuario = authentication.getName();
        Resource resource = informeService.descargarInforme(id, usuario);
        
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"informe_" + id + "\"")
            .body(resource);
    }
    
    @DeleteMapping("/limpiar")
    @Operation(summary = "Eliminar informes antiguos")
    public ResponseEntity<Void> eliminarInformesAntiguos() {
        informeService.eliminarInformesAntiguos(30); // Eliminar informes de más de 30 días
        return ResponseEntity.ok().build();
    }
}