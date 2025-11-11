package com.example.Gestion.de.prestamos.domain.service;

import com.example.Gestion.de.prestamos.application.dto.PrestamoDTO;
import com.example.Gestion.de.prestamos.application.mapper.PrestamoMapper;
import com.example.Gestion.de.prestamos.config.PrestamosProperties;
import com.example.Gestion.de.prestamos.domain.model.Multa;
import com.example.Gestion.de.prestamos.domain.model.Prestamo;
import com.example.Gestion.de.prestamos.domain.repository.MultaRepository;
import com.example.Gestion.de.prestamos.domain.repository.PrestamoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final MultaRepository multaRepository;
    private final PrestamosProperties properties;

    public PrestamoService(PrestamoRepository prestamoRepository,
                           MultaRepository multaRepository,
                           PrestamosProperties properties) {
        this.prestamoRepository = prestamoRepository;
        this.multaRepository = multaRepository;
        this.properties = properties;
    }

    @Transactional
    public PrestamoDTO crearPrestamo(PrestamoDTO dto) {
        // Validación simple: no permitir prestar un libro si está activo o vencido
        boolean enUso = prestamoRepository.existsByEjemplarIdAndEstadoIn(
                dto.getLibroId(), // Usar libroId del DTO
                List.of(Prestamo.PrestamoEstado.activo, Prestamo.PrestamoEstado.vencido)
        );
        if (enUso) {
            throw new IllegalStateException("El libro ya está prestado");
        }

        Prestamo entidad = PrestamoMapper.toEntity(dto);
        if (entidad.getFechaPrestamo() == null) {
            entidad.setFechaPrestamo(LocalDate.now());
        }
        if (entidad.getFechaVencimiento() == null) {
            entidad.setFechaVencimiento(entidad.getFechaPrestamo().plusDays(properties.getDiasPorDefecto()));
        }
        if (entidad.getEstado() == null) {
            entidad.setEstado(Prestamo.PrestamoEstado.pendiente); // Estado inicial: pendiente
        }
        if (entidad.getRenovaciones() == null) {
            entidad.setRenovaciones(0);
        }

        Prestamo guardado = prestamoRepository.save(entidad);
        return PrestamoMapper.toDTO(guardado);
    }

    public Optional<PrestamoDTO> obtenerPorId(Long id) {
        return prestamoRepository.findById(id).map(PrestamoMapper::toDTO);
    }

    public List<PrestamoDTO> listarPorUsuario(Long usuarioId) {
        return prestamoRepository.findByUsuarioId(usuarioId)
                .stream().map(PrestamoMapper::toDTO).toList();
    }

    public List<PrestamoDTO> listarPorEstado(String estado) {
        // Aceptar estado en minúsculas desde el API
        String estadoLower = estado.toLowerCase();
        Prestamo.PrestamoEstado e = Prestamo.PrestamoEstado.valueOf(estadoLower);
        return prestamoRepository.findByEstado(e)
                .stream().map(PrestamoMapper::toDTO).toList();
    }

    @Transactional
    public PrestamoDTO renovar(Long idPrestamo) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado"));
        if (prestamo.getEstado() != Prestamo.PrestamoEstado.activo && prestamo.getEstado() != Prestamo.PrestamoEstado.vencido) {
            throw new IllegalStateException("Solo se puede renovar un préstamo activo o vencido");
        }
        if (prestamo.getRenovaciones() >= properties.getMaxRenovaciones()) {
            throw new IllegalStateException("Se alcanzó el máximo de renovaciones");
        }
        prestamo.setRenovaciones(prestamo.getRenovaciones() + 1);
        prestamo.setFechaVencimiento(prestamo.getFechaVencimiento().plusDays(properties.getDiasPorDefecto()));
        // Si estaba vencido pero se renueva, se vuelve activo
        if (prestamo.getEstado() == Prestamo.PrestamoEstado.vencido) {
            prestamo.setEstado(Prestamo.PrestamoEstado.activo);
        }
        return PrestamoMapper.toDTO(prestamoRepository.save(prestamo));
    }

    @Transactional
    public PrestamoDTO devolver(Long idPrestamo) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado"));
        if (prestamo.getEstado() == Prestamo.PrestamoEstado.devuelto) {
            return PrestamoMapper.toDTO(prestamo); // idempotente
        }
        prestamo.setFechaDevolucion(LocalDate.now());
        prestamo.setEstado(Prestamo.PrestamoEstado.devuelto);
        return PrestamoMapper.toDTO(prestamoRepository.save(prestamo));
    }

    @Transactional
    public void evaluarAtrasosYGenerarMultas() {
        LocalDate hoy = LocalDate.now();
        List<Prestamo> vencidos = prestamoRepository.findByEstadoNotAndFechaVencimientoBefore(Prestamo.PrestamoEstado.devuelto, hoy);
        for (Prestamo p : vencidos) {
            long dias = ChronoUnit.DAYS.between(p.getFechaVencimiento(), hoy);
            if (dias <= 0) continue;
            p.setEstado(Prestamo.PrestamoEstado.vencido);
            BigDecimal monto = properties.getTarifaDiaria().multiply(BigDecimal.valueOf(dias));

            Multa multa = Multa.builder()
                    .prestamo(p)
                    .diasMora((int) dias)
                    .monto(monto)
                    .estado(Multa.MultaEstado.PENDIENTE)
                    .motivo("Devolución atrasada")
                    .build();
            multaRepository.save(multa);
            prestamoRepository.save(p);
        }
    }
}
