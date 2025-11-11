package com.example.gestion.de.informes.repository;

import com.example.gestion.de.informes.entity.Estadistica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EstadisticaRepository extends JpaRepository<Estadistica, Long> {
    
    Optional<Estadistica> findByCategoriaAndTipoAndFechaEstadistica(
        String categoria, String tipo, LocalDate fechaEstadistica);
    
    List<Estadistica> findByCategoriaAndFechaEstadisticaBetween(
        String categoria, LocalDate inicio, LocalDate fin);
    
    @Query("SELECT e FROM Estadistica e WHERE e.fechaEstadistica = " +
           "(SELECT MAX(e2.fechaEstadistica) FROM Estadistica e2 WHERE e2.categoria = :categoria AND e2.tipo = :tipo)")
    Optional<Estadistica> findUltimaEstadistica(String categoria, String tipo);
    
    List<Estadistica> findByTipoOrderByFechaEstadisticaDesc(String tipo);
}