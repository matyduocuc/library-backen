package com.example.Gestion.de.prestamos.application.mapper;

import com.example.Gestion.de.prestamos.application.dto.PrestamoDTO;
import com.example.Gestion.de.prestamos.domain.model.Prestamo;
import com.example.Gestion.de.prestamos.util.UuidConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class PrestamoMapper {
    private PrestamoMapper() {}

    public static PrestamoDTO toDTO(Prestamo p) {
        if (p == null) return null;
        
        PrestamoDTO dto = new PrestamoDTO();
        
        // Convertir IDs de Long a String (UUID)
        dto.setIdFromLong(p.getId());
        dto.setUsuarioIdFromLong(p.getUsuarioId());
        dto.setLibroIdFromLong(p.getEjemplarId());
        
        // Convertir fechas de LocalDate a String ISO-8601
        dto.setFechaPrestamoFromLocalDate(p.getFechaPrestamo());
        dto.setFechaVencimientoFromLocalDate(p.getFechaVencimiento());
        dto.setFechaDevolucionFromLocalDate(p.getFechaDevolucion());
        
        // Estado en minúsculas
        String estadoStr = p.getEstado() != null ? p.getEstado().name().toLowerCase() : "pendiente";
        
        // Lógica de vencido: si hoy > fechaVencimiento y no está devuelto, marcar como vencido
        LocalDate hoy = LocalDate.now();
        if (p.getEstado() != Prestamo.PrestamoEstado.devuelto 
                && p.getFechaVencimiento() != null 
                && hoy.isAfter(p.getFechaVencimiento())) {
            estadoStr = "vencido";
        }
        
        dto.setEstado(estadoStr);
        dto.setRenovaciones(p.getRenovaciones());
        dto.setObservaciones(p.getObservaciones());
        
        return dto;
    }

    public static Prestamo toEntity(PrestamoDTO dto) {
        if (dto == null) return null;
        
        Prestamo.PrestamoEstado estado = null;
        if (dto.getEstado() != null && !dto.getEstado().isBlank()) {
            String estadoStr = dto.getEstado().toLowerCase();
            try {
                estado = Prestamo.PrestamoEstado.valueOf(estadoStr);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Estado inválido: " + dto.getEstado());
            }
        }
        
        // Convertir String IDs a Long
        Long id = null;
        if (dto.getId() != null && !dto.getId().isEmpty()) {
            id = UuidConverter.uuidStringToLong(dto.getId());
        }
        
        Long usuarioId = null;
        if (dto.getUsuarioId() != null && !dto.getUsuarioId().isEmpty()) {
            usuarioId = UuidConverter.uuidStringToLong(dto.getUsuarioId());
        }
        
        Long ejemplarId = null;
        if (dto.getLibroId() != null && !dto.getLibroId().isEmpty()) {
            ejemplarId = UuidConverter.uuidStringToLong(dto.getLibroId());
        }
        
        // Convertir fechas de String ISO-8601 a LocalDate
        LocalDate fechaPrestamo = null;
        if (dto.getFechaPrestamo() != null && !dto.getFechaPrestamo().isEmpty()) {
            fechaPrestamo = LocalDate.parse(dto.getFechaPrestamo(), DateTimeFormatter.ISO_LOCAL_DATE);
        }
        
        LocalDate fechaVencimiento = null;
        if (dto.getFechaVencimiento() != null && !dto.getFechaVencimiento().isEmpty()) {
            fechaVencimiento = LocalDate.parse(dto.getFechaVencimiento(), DateTimeFormatter.ISO_LOCAL_DATE);
        }
        
        LocalDate fechaDevolucion = null;
        if (dto.getFechaDevolucion() != null && !dto.getFechaDevolucion().isEmpty()) {
            fechaDevolucion = LocalDate.parse(dto.getFechaDevolucion(), DateTimeFormatter.ISO_LOCAL_DATE);
        }
        
        return Prestamo.builder()
                .id(id)
                .usuarioId(usuarioId)
                .ejemplarId(ejemplarId)
                .fechaPrestamo(fechaPrestamo)
                .fechaVencimiento(fechaVencimiento)
                .fechaDevolucion(fechaDevolucion)
                .estado(estado)
                .renovaciones(dto.getRenovaciones())
                .observaciones(dto.getObservaciones())
                .build();
    }
}
