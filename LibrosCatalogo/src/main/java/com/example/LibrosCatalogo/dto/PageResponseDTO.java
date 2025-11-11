package com.example.LibrosCatalogo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para respuestas paginadas
 * Compatible con app Android LibreAI Users
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta paginada")
public class PageResponseDTO<T> {
    
    @Schema(description = "Número de página (0-indexed)", example = "0")
    private Integer page;
    
    @Schema(description = "Tamaño de página", example = "20")
    private Integer pageSize;
    
    @Schema(description = "Total de elementos", example = "150")
    private Long total;
    
    @Schema(description = "Total de páginas", example = "8")
    private Integer totalPages;
    
    @Schema(description = "Elementos de la página actual")
    private List<T> items;
    
    public static <T> PageResponseDTO<T> of(Integer page, Integer pageSize, Long total, List<T> items) {
        int totalPages = (int) Math.ceil((double) total / pageSize);
        return PageResponseDTO.<T>builder()
                .page(page)
                .pageSize(pageSize)
                .total(total)
                .totalPages(totalPages)
                .items(items)
                .build();
    }
}

