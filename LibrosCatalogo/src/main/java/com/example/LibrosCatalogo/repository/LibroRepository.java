package com.example.LibrosCatalogo.repository;

import com.example.LibrosCatalogo.model.Libro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {
    
    Optional<Libro> findByIsbn(String isbn);
    List<Libro> findByTituloContainingIgnoreCase(String titulo);
    List<Libro> findByAutorNombreContainingIgnoreCase(String autorNombre);
    List<Libro> findByCategoriaNombre(String categoriaNombre);
    List<Libro> findByActivoTrue();
    Page<Libro> findByActivoTrue(Pageable pageable);
    List<Libro> findByCantidadDisponibleGreaterThan(Integer cantidad);
    Page<Libro> findByCantidadDisponibleGreaterThan(Integer cantidad, Pageable pageable);
    Page<Libro> findByCategoriaNombre(String categoriaNombre, Pageable pageable);
    Page<Libro> findByAutorNombreContainingIgnoreCase(String autorNombre, Pageable pageable);
    
    @Query("SELECT l FROM Libro l WHERE " +
           "LOWER(l.titulo) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(l.autor.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(l.autor.apellido) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(l.editorial) LIKE LOWER(CONCAT('%', :termino, '%'))")
    List<Libro> buscarPorTermino(@Param("termino") String termino);
    
    boolean existsByIsbn(String isbn);
}