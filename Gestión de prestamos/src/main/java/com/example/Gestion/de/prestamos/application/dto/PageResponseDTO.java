package com.example.Gestion.de.prestamos.application.dto;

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
public class PageResponseDTO<T> {
    
    private Integer page;
    private Integer pageSize;
    private Long total;
    private Integer totalPages;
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

