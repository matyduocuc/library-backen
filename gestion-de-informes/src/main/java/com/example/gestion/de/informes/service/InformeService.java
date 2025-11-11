package com.example.gestion.de.informes.service;

import com.example.gestion.de.informes.client.LibroClient;
import com.example.gestion.de.informes.client.PrestamoClient;
import com.example.gestion.de.informes.client.UsuarioClient;
import com.example.gestion.de.informes.dto.*;
import com.example.gestion.de.informes.model.Informe;
import com.example.gestion.de.informes.repository.InformeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestión de informes
 * Organizado y optimizado para comunicación con otros microservicios
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InformeService {

    private final InformeRepository informeRepository;
    private final UsuarioClient usuarioClient;
    private final PrestamoClient prestamoClient;
    private final LibroClient libroClient;

    /**
     * Crea un nuevo informe validando que existan usuario y préstamo
     */
    @Transactional
    public InformeDTO crearInforme(InformeCreateRequest request) {
        log.info("Creando informe para usuario {} y préstamo {}", request.getUsuarioId(), request.getPrestamoId());
        
        // Validar que el usuario existe
        UsuarioDTO usuario = usuarioClient.obtenerUsuarioPorId(request.getUsuarioId());
        if (usuario == null || !Boolean.TRUE.equals(usuario.getActivo())) {
            throw new RuntimeException("Usuario no encontrado o inactivo");
        }
        
        // Validar que el préstamo existe
        PrestamoDTO prestamo = prestamoClient.obtenerPrestamoPorId(request.getPrestamoId());
        if (prestamo == null) {
            throw new RuntimeException("Préstamo no encontrado");
        }
        
        // Validar que el préstamo pertenece al usuario
        if (!prestamo.getUsuarioId().equals(request.getUsuarioId())) {
            throw new RuntimeException("El préstamo no pertenece al usuario especificado");
        }
        
        // Crear y guardar el informe
        Informe informe = Informe.builder()
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .usuarioId(request.getUsuarioId())
                .prestamoId(request.getPrestamoId())
                .build();
        
        Informe informeGuardado = informeRepository.save(informe);
        log.info("Informe creado exitosamente con ID: {}", informeGuardado.getId());
        
        return convertirADTO(informeGuardado, usuario, prestamo);
    }

    /**
     * Obtiene todos los informes con información enriquecida
     */
    @Transactional(readOnly = true)
    public List<InformeDTO> listarTodos() {
        log.debug("Listando todos los informes");
        return informeRepository.findAll().stream()
                .map(this::enriquecerInforme)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene un informe por ID con información enriquecida
     */
    @Transactional(readOnly = true)
    public InformeDTO obtenerPorId(Long id) {
        log.debug("Obteniendo informe con ID: {}", id);
        Informe informe = informeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Informe no encontrado con ID: " + id));
        
        return enriquecerInforme(informe);
    }

    /**
     * Actualiza un informe existente
     */
    @Transactional
    public InformeDTO actualizarInforme(Long id, InformeCreateRequest request) {
        log.info("Actualizando informe con ID: {}", id);
        
        Informe informe = informeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Informe no encontrado con ID: " + id));
        
        // Validar usuario y préstamo si se están actualizando
        UsuarioDTO usuario = null;
        PrestamoDTO prestamo = null;
        
        if (request.getUsuarioId() != null && !request.getUsuarioId().equals(informe.getUsuarioId())) {
            usuario = usuarioClient.obtenerUsuarioPorId(request.getUsuarioId());
        }
        
        if (request.getPrestamoId() != null && !request.getPrestamoId().equals(informe.getPrestamoId())) {
            prestamo = prestamoClient.obtenerPrestamoPorId(request.getPrestamoId());
        }
        
        // Actualizar campos
        if (request.getTitulo() != null) {
            informe.setTitulo(request.getTitulo());
        }
        if (request.getDescripcion() != null) {
            informe.setDescripcion(request.getDescripcion());
        }
        if (request.getUsuarioId() != null) {
            informe.setUsuarioId(request.getUsuarioId());
        }
        if (request.getPrestamoId() != null) {
            informe.setPrestamoId(request.getPrestamoId());
        }
        
        Informe informeActualizado = informeRepository.save(informe);
        
        // Obtener datos completos si no se obtuvieron antes
        if (usuario == null) {
            usuario = usuarioClient.obtenerUsuarioPorId(informeActualizado.getUsuarioId());
        }
        if (prestamo == null) {
            prestamo = prestamoClient.obtenerPrestamoPorId(informeActualizado.getPrestamoId());
        }
        
        return convertirADTO(informeActualizado, usuario, prestamo);
    }

    /**
     * Elimina un informe
     */
    @Transactional
    public void eliminarInforme(Long id) {
        log.info("Eliminando informe con ID: {}", id);
        if (!informeRepository.existsById(id)) {
            throw new RuntimeException("Informe no encontrado con ID: " + id);
        }
        informeRepository.deleteById(id);
        log.info("Informe eliminado exitosamente");
    }

    /**
     * Enriquece un informe con datos de otros microservicios
     */
    private InformeDTO enriquecerInforme(Informe informe) {
        try {
            UsuarioDTO usuario = usuarioClient.obtenerUsuarioPorId(informe.getUsuarioId());
            PrestamoDTO prestamo = prestamoClient.obtenerPrestamoPorId(informe.getPrestamoId());
            
            // Obtener información del libro si está disponible
            LibroDTO libro = null;
            if (prestamo.getLibroId() != null) {
                try {
                    libro = libroClient.obtenerLibroPorId(prestamo.getLibroId());
                } catch (Exception e) {
                    log.warn("No se pudo obtener información del libro {}: {}", prestamo.getLibroId(), e.getMessage());
                }
            }
            
            return convertirADTO(informe, usuario, prestamo, libro);
        } catch (Exception e) {
            log.error("Error al enriquecer informe {}: {}", informe.getId(), e.getMessage());
            // Retornar DTO básico si falla la comunicación
            InformeDTO dto = new InformeDTO();
            dto.setIdFromLong(informe.getId());
            dto.setUsuarioIdFromLong(informe.getUsuarioId());
            dto.setPrestamoIdFromLong(informe.getPrestamoId());
            dto.setTitulo(informe.getTitulo());
            dto.setDescripcion(informe.getDescripcion());
            dto.setFechaCreacionFromLocalDateTime(informe.getFechaCreacion());
            return dto;
        }
    }

    /**
     * Convierte entidad Informe a DTO con datos enriquecidos
     */
    private InformeDTO convertirADTO(Informe informe, UsuarioDTO usuario, PrestamoDTO prestamo) {
        return convertirADTO(informe, usuario, prestamo, null);
    }

    /**
     * Convierte entidad Informe a DTO con datos enriquecidos incluyendo libro
     */
    private InformeDTO convertirADTO(Informe informe, UsuarioDTO usuario, PrestamoDTO prestamo, LibroDTO libro) {
        InformeDTO dto = new InformeDTO();
        // Convertir IDs de Long a String (UUID)
        dto.setIdFromLong(informe.getId());
        dto.setUsuarioIdFromLong(informe.getUsuarioId());
        dto.setPrestamoIdFromLong(informe.getPrestamoId());
        dto.setTitulo(informe.getTitulo());
        dto.setDescripcion(informe.getDescripcion());
        // Convertir fecha de LocalDateTime a String ISO-8601 UTC
        dto.setFechaCreacionFromLocalDateTime(informe.getFechaCreacion());

        if (usuario != null) {
            dto.setUsuarioNombre(usuario.getNombre() + " " + usuario.getApellido());
            dto.setUsuarioEmail(usuario.getEmail());
        }

        if (prestamo != null) {
            dto.setPrestamoEstado(prestamo.getEstado());
            // Convertir libroId si viene como String del préstamo
            if (prestamo.getLibroId() != null) {
                dto.setLibroId(prestamo.getLibroId()); // Ya viene como String del préstamo
            }
        }

        if (libro != null) {
            dto.setLibroTitulo(libro.getTitulo());
        }

        return dto;
    }
}

