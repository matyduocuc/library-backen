package com.example.gestion.de.informes.repository;

import com.example.gestion.de.informes.entity.Informe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InformeRepository extends JpaRepository<Informe, Long> {
    
    List<Informe> findByUsuarioSolicitante(String usuarioSolicitante);
    
    List<Informe> findByTipo(String tipo);
    
    List<Informe> findByEstado(String estado);
    
    List<Informe> findByFechaSolicitudBetween(LocalDateTime inicio, LocalDateTime fin);
    
    Optional<Informe> findByIdAndUsuarioSolicitante(Long id, String usuarioSolicitante);
    
    @Query("SELECT i FROM Informe i WHERE i.fechaSolicitud < :fechaLimite AND i.estado = 'COMPLETADO'")
    List<Informe> findInformesAntiguos(LocalDateTime fechaLimite);
    
    long countByEstado(String estado);
}