package com.example.LibrosCatalogo.dto;

import com.example.LibrosCatalogo.util.UuidConverter;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Schema(description = "DTO que representa un libro en el sistema")
public class LibroDTO {
    
    @Schema(description = "ID único del libro (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
    private String id;

    @Schema(description = "Título del libro", example = "Cien Años de Soledad", required = true)
    private String titulo;

    @Schema(description = "ISBN del libro", example = "978-8437604947", required = true)
    private String isbn;

    @Schema(description = "Descripción del libro", example = "Una obra maestra de la literatura hispanoamericana")
    private String descripcion;

    @Schema(description = "Año de publicación", example = "1967")
    private Integer anio;

    @Schema(description = "Editorial del libro", example = "Sudamericana")
    private String editorial;

    @Schema(description = "Idioma del libro", example = "Español")
    private String idioma;

    @Schema(description = "Número de páginas", example = "471")
    private Integer paginas;

    @Schema(description = "URL de la portada del libro", example = "https://images.example.com/cien-anios.jpg")
    private String portadaUrl;

    @Schema(description = "Cantidad total de ejemplares (stock)", example = "10")
    private Integer stock;

    @Schema(description = "Cantidad de ejemplares disponibles", example = "8")
    private Integer disponibles;

    @Schema(description = "Indica si el libro está activo", example = "true")
    private Boolean activo;

    @Schema(description = "Fecha de creación del registro (ISO-8601 UTC)", example = "2024-03-15T14:30:00Z")
    private String fechaCreacion;

    @Schema(description = "Información del autor")
    private AutorDTO autor;

    @Schema(description = "Información de la categoría")
    private CategoriaDTO categoria;

    // Constructores
    public LibroDTO() {}

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    // Método helper para establecer ID desde Long (compatibilidad)
    public void setIdFromLong(Long id) { 
        this.id = UuidConverter.longToUuidString(id); 
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }

    public String getEditorial() { return editorial; }
    public void setEditorial(String editorial) { this.editorial = editorial; }

    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }

    public Integer getPaginas() { return paginas; }
    public void setPaginas(Integer paginas) { this.paginas = paginas; }

    public String getPortadaUrl() { return portadaUrl; }
    public void setPortadaUrl(String portadaUrl) { this.portadaUrl = portadaUrl; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public Integer getDisponibles() { return disponibles; }
    public void setDisponibles(Integer disponibles) { this.disponibles = disponibles; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    
    // Método helper para establecer fecha desde LocalDateTime (compatibilidad)
    public void setFechaCreacionFromLocalDateTime(LocalDateTime fechaCreacion) {
        if (fechaCreacion != null) {
            this.fechaCreacion = fechaCreacion.atOffset(ZoneOffset.UTC)
                    .format(DateTimeFormatter.ISO_INSTANT);
        }
    }

    public AutorDTO getAutor() { return autor; }
    public void setAutor(AutorDTO autor) { this.autor = autor; }

    public CategoriaDTO getCategoria() { return categoria; }
    public void setCategoria(CategoriaDTO categoria) { this.categoria = categoria; }

    @Schema(description = "DTO que representa un autor")
    public static class AutorDTO {
        @Schema(description = "ID único del autor (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
        private String id;

        @Schema(description = "Nombre del autor", example = "Gabriel")
        private String nombre;

        @Schema(description = "Apellido del autor", example = "García Márquez")
        private String apellido;

        @Schema(description = "Nacionalidad del autor", example = "Colombiano")
        private String nacionalidad;
        
        @Schema(description = "Nombre completo del autor", example = "Gabriel García Márquez")
        private String nombreCompleto;

        // Getters y Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public void setIdFromLong(Long id) {
            this.id = UuidConverter.longToUuidString(id);
        }
        
        public String getNombreCompleto() {
            if (nombreCompleto != null) return nombreCompleto;
            if (nombre != null && apellido != null) {
                return nombre + " " + apellido;
            }
            return nombre != null ? nombre : apellido;
        }
        
        public void setNombreCompleto(String nombreCompleto) {
            this.nombreCompleto = nombreCompleto;
        }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getApellido() { return apellido; }
        public void setApellido(String apellido) { this.apellido = apellido; }

        public String getNacionalidad() { return nacionalidad; }
        public void setNacionalidad(String nacionalidad) { this.nacionalidad = nacionalidad; }
    }

    @Schema(description = "DTO que representa una categoría")
    public static class CategoriaDTO {
        @Schema(description = "ID único de la categoría (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
        private String id;

        @Schema(description = "Nombre de la categoría", example = "Ficción")
        private String nombre;

        @Schema(description = "Descripción de la categoría", example = "Novelas de ficción y literatura imaginativa")
        private String descripcion;

        // Getters y Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public void setIdFromLong(Long id) {
            this.id = UuidConverter.longToUuidString(id);
        }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    }
}
