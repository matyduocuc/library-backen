package com.example.gestion.de.informes.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Propiedades de configuración para URLs de microservicios
 */
@Configuration
@ConfigurationProperties(prefix = "microservicios")
@Getter
@Setter
public class MicroserviciosProperties {
    private String usuariosUrl = "http://localhost:8081/api/v1/usuarios";
    private String prestamosUrl = "http://localhost:8083/api/v1/prestamos";
    private String librosUrl = "http://localhost:8082/api/v1/libros";
}

