package com.example.LibrosCatalogo.service;

import com.example.LibrosCatalogo.dto.LibroCreateRequest;
import com.example.LibrosCatalogo.dto.LibroDTO;
import com.example.LibrosCatalogo.dto.BusquedaRequest;
import com.example.LibrosCatalogo.dto.PageResponseDTO;

import java.util.List;

public interface LibroService {
    LibroDTO crearLibro(LibroCreateRequest request);
    LibroDTO actualizarLibro(Long id, LibroCreateRequest request);
    void eliminarLibro(Long id);
    LibroDTO obtenerLibroPorId(Long id);
    List<LibroDTO> obtenerTodosLosLibros();
    PageResponseDTO<LibroDTO> obtenerTodosLosLibrosPaginado(Integer page, Integer pageSize);
    List<LibroDTO> buscarLibros(BusquedaRequest request);
    PageResponseDTO<LibroDTO> buscarLibrosPaginado(BusquedaRequest request, Integer page, Integer pageSize);
    List<LibroDTO> obtenerLibrosDisponibles();
    PageResponseDTO<LibroDTO> obtenerLibrosDisponiblesPaginado(Integer page, Integer pageSize);
    List<LibroDTO> obtenerLibrosPorCategoria(String categoria);
    PageResponseDTO<LibroDTO> obtenerLibrosPorCategoriaPaginado(String categoria, Integer page, Integer pageSize);
    List<LibroDTO> obtenerLibrosPorAutor(String autor);
    PageResponseDTO<LibroDTO> obtenerLibrosPorAutorPaginado(String autor, Integer page, Integer pageSize);
    LibroDTO actualizarStock(Long id, Integer nuevaCantidad);
    boolean existeLibroPorIsbn(String isbn);
}