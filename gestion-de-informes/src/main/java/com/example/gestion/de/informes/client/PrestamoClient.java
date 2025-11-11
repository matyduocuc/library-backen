package com.example.gestion.de.informes.client;

import com.example.gestion.de.informes.config.MicroserviciosProperties;
import com.example.gestion.de.informes.dto.PrestamoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente HTTP para comunicarse con el microservicio de Préstamos
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PrestamoClient {

    private final RestTemplate restTemplate;
    private final MicroserviciosProperties properties;

    public PrestamoDTO obtenerPrestamoPorId(Long id) {
        try {
            String url = properties.getPrestamosUrl() + "/" + id;
            log.debug("Obteniendo préstamo desde: {}", url);
            return restTemplate.getForObject(url, PrestamoDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Préstamo no encontrado con ID: {}", id);
            throw new RuntimeException("Préstamo no encontrado con ID: " + id);
        } catch (Exception e) {
            log.error("Error al obtener préstamo con ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al comunicarse con el servicio de préstamos: " + e.getMessage());
        }
    }
}

