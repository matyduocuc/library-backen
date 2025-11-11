package com.example.gestion.de.informes.client;

import com.example.gestion.de.informes.config.MicroserviciosProperties;
import com.example.gestion.de.informes.dto.LibroDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente HTTP para comunicarse con el microservicio de Libros
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LibroClient {

    private final RestTemplate restTemplate;
    private final MicroserviciosProperties properties;

    public LibroDTO obtenerLibroPorId(Long id) {
        try {
            String url = properties.getLibrosUrl() + "/" + id;
            log.debug("Obteniendo libro desde: {}", url);
            return restTemplate.getForObject(url, LibroDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Libro no encontrado con ID: {}", id);
            throw new RuntimeException("Libro no encontrado con ID: " + id);
        } catch (Exception e) {
            log.error("Error al obtener libro con ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al comunicarse con el servicio de libros: " + e.getMessage());
        }
    }
}

