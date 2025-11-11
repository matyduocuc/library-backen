package com.example.Gestion.de.prestamos.application.controller;

import com.example.Gestion.de.prestamos.application.dto.PrestamoDTO;
import com.example.Gestion.de.prestamos.application.dto.PageResponseDTO;
import com.example.Gestion.de.prestamos.domain.service.PrestamoService;
import com.example.Gestion.de.prestamos.util.UuidConverter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;
    // Cache simple para idempotencia (en producción usar Redis o similar)
    private final Map<String, PrestamoDTO> idempotencyCache = new ConcurrentHashMap<>();

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @PostMapping
    public ResponseEntity<PrestamoDTO> crear(
            @RequestBody @Valid PrestamoDTO dto,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        
        // Verificar idempotencia
        if (idempotencyKey != null && !idempotencyKey.isEmpty()) {
            PrestamoDTO cached = idempotencyCache.get(idempotencyKey);
            if (cached != null) {
                return ResponseEntity.ok(cached);
            }
        }
        
        PrestamoDTO creado = prestamoService.crearPrestamo(dto);
        
        // Guardar en cache de idempotencia (limpiar después de 24 horas en producción)
        if (idempotencyKey != null && !idempotencyKey.isEmpty()) {
            idempotencyCache.put(idempotencyKey, creado);
        }
        
        return ResponseEntity.created(URI.create("/api/v1/prestamos/" + creado.getId())).body(creado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrestamoDTO> obtener(
            @PathVariable String id) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            return ResponseEntity.notFound().build();
        }
        return prestamoService.obtenerPorId(idLong)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<PageResponseDTO<PrestamoDTO>> listarPorUsuario(
            @PathVariable String usuarioId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long usuarioIdLong = UuidConverter.uuidStringToLong(usuarioId);
        if (usuarioIdLong == null) {
            return ResponseEntity.badRequest().build();
        }
        List<PrestamoDTO> prestamos = prestamoService.listarPorUsuario(usuarioIdLong);
        // Paginación manual (mejorar con repositorio paginado)
        int start = page * pageSize;
        int end = Math.min(start + pageSize, prestamos.size());
        List<PrestamoDTO> paginados = start < prestamos.size() 
                ? prestamos.subList(start, end) 
                : List.of();
        PageResponseDTO<PrestamoDTO> response = PageResponseDTO.of(page, pageSize, (long) prestamos.size(), paginados);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<PageResponseDTO<PrestamoDTO>> listarPorEstado(
            @PathVariable String estado,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        List<PrestamoDTO> prestamos = prestamoService.listarPorEstado(estado);
        // Paginación manual
        int start = page * pageSize;
        int end = Math.min(start + pageSize, prestamos.size());
        List<PrestamoDTO> paginados = start < prestamos.size() 
                ? prestamos.subList(start, end) 
                : List.of();
        PageResponseDTO<PrestamoDTO> response = PageResponseDTO.of(page, pageSize, (long) prestamos.size(), paginados);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/renovar")
    public ResponseEntity<PrestamoDTO> renovar(@PathVariable String id) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(prestamoService.renovar(idLong));
    }

    @PostMapping("/{id}/devolver")
    public ResponseEntity<PrestamoDTO> devolver(
            @PathVariable String id,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            return ResponseEntity.badRequest().build();
        }
        
        // Verificar idempotencia
        if (idempotencyKey != null && !idempotencyKey.isEmpty()) {
            String cacheKey = "devolver-" + idempotencyKey;
            PrestamoDTO cached = idempotencyCache.get(cacheKey);
            if (cached != null) {
                return ResponseEntity.ok(cached);
            }
        }
        
        PrestamoDTO devuelto = prestamoService.devolver(idLong);
        
        // Guardar en cache de idempotencia
        if (idempotencyKey != null && !idempotencyKey.isEmpty()) {
            String cacheKey = "devolver-" + idempotencyKey;
            idempotencyCache.put(cacheKey, devuelto);
        }
        
        return ResponseEntity.ok(devuelto);
    }
}
