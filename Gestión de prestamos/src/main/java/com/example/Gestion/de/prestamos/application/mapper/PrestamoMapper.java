package com.example.Gestion.de.prestamos.application.mapper;

import com.example.Gestion.de.prestamos.application.dto.PrestamoDTO;
import com.example.Gestion.de.prestamos.domain.model.Prestamo;

public final class PrestamoMapper {
    private PrestamoMapper() {}

    public static PrestamoDTO toDTO(Prestamo p) {
        if (p == null) return null;
        return PrestamoDTO.builder()
                .id(p.getId())
                .usuarioId(p.getUsuarioId())
                .libroId(p.getEjemplarId()) // Mapeo: ejemplarId en BD -> libroId en DTO
                .fechaPrestamo(p.getFechaPrestamo())
                .fechaVencimiento(p.getFechaVencimiento())
                .fechaDevolucion(p.getFechaDevolucion())
                .estado(p.getEstado().name().toLowerCase()) // Estados en minúsculas
                .renovaciones(p.getRenovaciones())
                .observaciones(p.getObservaciones())
                .build();
    }

    public static Prestamo toEntity(PrestamoDTO dto) {
        if (dto == null) return null;
        Prestamo.PrestamoEstado estado = null;
        if (dto.getEstado() != null && !dto.getEstado().isBlank()) {
            // Convertir a mayúsculas para el enum, pero aceptar minúsculas en el DTO
            String estadoStr = dto.getEstado().toLowerCase();
            try {
                estado = Prestamo.PrestamoEstado.valueOf(estadoStr);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Estado inválido: " + dto.getEstado());
            }
        }
        return Prestamo.builder()
                .id(dto.getId())
                .usuarioId(dto.getUsuarioId())
                .ejemplarId(dto.getLibroId()) // Mapeo: libroId en DTO -> ejemplarId en BD
                .fechaPrestamo(dto.getFechaPrestamo())
                .fechaVencimiento(dto.getFechaVencimiento())
                .fechaDevolucion(dto.getFechaDevolucion())
                .estado(estado)
                .renovaciones(dto.getRenovaciones())
                .observaciones(dto.getObservaciones())
                .build();
    }
}
