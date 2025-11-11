package com.example.gestion.de.informes.client;

import com.example.gestion.de.informes.config.MicroserviciosProperties;
import com.example.gestion.de.informes.dto.UsuarioDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente HTTP para comunicarse con el microservicio de Usuarios
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class UsuarioClient {

    private final RestTemplate restTemplate;
    private final MicroserviciosProperties properties;

    public UsuarioDTO obtenerUsuarioPorId(Long id) {
        try {
            String url = properties.getUsuariosUrl() + "/" + id;
            log.debug("Obteniendo usuario desde: {}", url);
            return restTemplate.getForObject(url, UsuarioDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Usuario no encontrado con ID: {}", id);
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        } catch (Exception e) {
            log.error("Error al obtener usuario con ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al comunicarse con el servicio de usuarios: " + e.getMessage());
        }
    }
}

