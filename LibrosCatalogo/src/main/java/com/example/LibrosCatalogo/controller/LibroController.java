package com.example.LibrosCatalogo.controller;

import com.example.LibrosCatalogo.dto.*;
import com.example.LibrosCatalogo.service.LibroService;
import com.example.LibrosCatalogo.util.UuidConverter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/libros")
@Tag(name = "Libros", description = "API para gestión del catálogo de libros")
public class LibroController {

    private final LibroService libroService;

    @Autowired
    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @Operation(summary = "Crear un nuevo libro", description = "Registra un nuevo libro en el catálogo")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Libro creado exitosamente",
                    content = @Content(schema = @Schema(implementation = LibroDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "409", description = "El ISBN ya existe")
    })
    @PostMapping
    public ResponseEntity<LibroDTO> crearLibro(
            @Parameter(description = "Datos del libro a crear", required = true)
            @RequestBody LibroCreateRequest request) {
        LibroDTO libroCreado = libroService.crearLibro(request);
        return ResponseEntity.ok(libroCreado);
    }

    @Operation(summary = "Actualizar un libro", description = "Actualiza la información de un libro existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Libro actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado"),
        @ApiResponse(responseCode = "409", description = "El nuevo ISBN ya existe")
    })
    @PutMapping("/{id}")
    public ResponseEntity<LibroDTO> actualizarLibro(
            @Parameter(description = "ID del libro a actualizar (UUID)", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String id,
            @Parameter(description = "Nuevos datos del libro", required = true)
            @RequestBody LibroCreateRequest request) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            throw new RuntimeException("Libro no encontrado con ID: " + id);
        }
        LibroDTO libroActualizado = libroService.actualizarLibro(idLong, request);
        return ResponseEntity.ok(libroActualizado);
    }

    @Operation(summary = "Eliminar un libro", description = "Elimina un libro del catálogo (eliminación lógica)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Libro eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<MensajeResponse> eliminarLibro(
            @Parameter(description = "ID del libro a eliminar (UUID)", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String id) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            throw new RuntimeException("Libro no encontrado con ID: " + id);
        }
        libroService.eliminarLibro(idLong);
        return ResponseEntity.ok(new MensajeResponse("Libro eliminado exitosamente"));
    }

    @Operation(summary = "Obtener libro por ID", description = "Recupera la información de un libro específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Libro encontrado"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<LibroDTO> obtenerLibroPorId(
            @Parameter(description = "ID del libro a buscar (UUID)", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String id) {
        // Convertir UUID String a Long (temporal hasta migración completa)
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            throw new RuntimeException("Libro no encontrado con ID: " + id);
        }
        LibroDTO libro = libroService.obtenerLibroPorId(idLong);
        return ResponseEntity.ok(libro);
    }

    @Operation(summary = "Listar todos los libros", description = "Obtiene una lista paginada de todos los libros activos en el catálogo")
    @ApiResponse(responseCode = "200", description = "Lista de libros obtenida exitosamente")
    @GetMapping
    public ResponseEntity<PageResponseDTO<LibroDTO>> obtenerTodosLosLibros(
            @Parameter(description = "Número de página (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Tamaño de página", example = "20")
            @RequestParam(defaultValue = "20") Integer pageSize) {
        PageResponseDTO<LibroDTO> libros = libroService.obtenerTodosLosLibrosPaginado(page, pageSize);
        return ResponseEntity.ok(libros);
    }

    @Operation(summary = "Búsqueda avanzada de libros", description = "Busca libros aplicando diversos filtros")
    @ApiResponse(responseCode = "200", description = "Resultados de búsqueda obtenidos exitosamente")
    @PostMapping("/buscar")
    public ResponseEntity<List<LibroDTO>> buscarLibros(
            @Parameter(description = "Criterios de búsqueda", required = true)
            @RequestBody BusquedaRequest request) {
        List<LibroDTO> libros = libroService.buscarLibros(request);
        return ResponseEntity.ok(libros);
    }

    @Operation(summary = "Obtener libros disponibles", description = "Lista todos los libros que tienen ejemplares disponibles")
    @ApiResponse(responseCode = "200", description = "Lista de libros disponibles obtenida exitosamente")
    @GetMapping("/disponibles")
    public ResponseEntity<List<LibroDTO>> obtenerLibrosDisponibles() {
        List<LibroDTO> libros = libroService.obtenerLibrosDisponibles();
        return ResponseEntity.ok(libros);
    }

    @Operation(summary = "Obtener libros por categoría", description = "Filtra libros por nombre de categoría")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de libros por categoría"),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
    })
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<LibroDTO>> obtenerLibrosPorCategoria(
            @Parameter(description = "Nombre de la categoría", required = true, example = "Ficción")
            @PathVariable String categoria) {
        List<LibroDTO> libros = libroService.obtenerLibrosPorCategoria(categoria);
        return ResponseEntity.ok(libros);
    }

    @Operation(summary = "Obtener libros por autor", description = "Filtra libros por nombre del autor")
    @ApiResponse(responseCode = "200", description = "Lista de libros del autor")
    @GetMapping("/autor/{autor}")
    public ResponseEntity<List<LibroDTO>> obtenerLibrosPorAutor(
            @Parameter(description = "Nombre del autor", required = true, example = "Gabriel García Márquez")
            @PathVariable String autor) {
        List<LibroDTO> libros = libroService.obtenerLibrosPorAutor(autor);
        return ResponseEntity.ok(libros);
    }

    @Operation(summary = "Actualizar stock", description = "Actualiza la cantidad total de ejemplares de un libro")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado")
    })
    @PatchMapping("/{id}/stock")
    public ResponseEntity<LibroDTO> actualizarStock(
            @Parameter(description = "ID del libro (UUID)", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String id,
            @Parameter(description = "Nueva cantidad total", required = true, example = "15")
            @RequestParam Integer cantidad) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            throw new RuntimeException("Libro no encontrado con ID: " + id);
        }
        LibroDTO libroActualizado = libroService.actualizarStock(idLong, cantidad);
        return ResponseEntity.ok(libroActualizado);
    }

    @Operation(summary = "Verificar ISBN", description = "Verifica si un ISBN ya está registrado en el sistema")
    @ApiResponse(responseCode = "200", description = "Resultado de la verificación")
    @GetMapping("/verificar-isbn/{isbn}")
    public ResponseEntity<MensajeResponse> verificarIsbn(
            @Parameter(description = "ISBN a verificar", required = true, example = "978-8437604947")
            @PathVariable String isbn) {
        boolean existe = libroService.existeLibroPorIsbn(isbn);
        String mensaje = existe ? "El ISBN ya está registrado" : "El ISBN está disponible";
        return ResponseEntity.ok(new MensajeResponse(mensaje, existe));
    }
}