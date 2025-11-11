package com.example.gestion.de.informes.controller;

import com.example.gestion.de.informes.dto.ErrorResponseDTO;
import com.example.gestion.de.informes.dto.InformeCreateRequest;
import com.example.gestion.de.informes.dto.InformeDTO;
import com.example.gestion.de.informes.service.InformeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Controlador REST para gestión de informes
 * Optimizado y organizado para comunicación con otros microservicios
 */
@RestController
@RequestMapping("/api/v1/informes")
@RequiredArgsConstructor
@Tag(name = "Informes", description = "API para gestión de informes")
@Slf4j
public class InformeController {

    private final InformeService informeService;

    @PostMapping
    @Operation(summary = "Crear un nuevo informe", 
               description = "Crea un informe asociado a un usuario y préstamo existentes")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Informe creado exitosamente",
                    content = @Content(schema = @Schema(implementation = InformeDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Usuario o préstamo no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "422", description = "Violación de regla de negocio",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<InformeDTO> crearInforme(
            @Parameter(description = "Datos del informe a crear", required = true)
            @Valid @RequestBody InformeCreateRequest request) {
        log.info("Recibida solicitud para crear informe");
        InformeDTO informeCreado = informeService.crearInforme(request);
        return ResponseEntity
                .created(URI.create("/api/v1/informes/" + informeCreado.getId()))
                .body(informeCreado);
    }

    @GetMapping
    @Operation(summary = "Listar todos los informes", 
               description = "Obtiene la lista de todos los informes con información enriquecida")
    @ApiResponse(responseCode = "200", description = "Lista de informes obtenida exitosamente")
    public ResponseEntity<List<InformeDTO>> listarInformes() {
        log.debug("Listando todos los informes");
        List<InformeDTO> informes = informeService.listarTodos();
        return ResponseEntity.ok(informes);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener informe por ID", 
               description = "Recupera un informe específico con información enriquecida")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Informe encontrado",
                    content = @Content(schema = @Schema(implementation = InformeDTO.class))),
        @ApiResponse(responseCode = "404", description = "Informe no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<InformeDTO> obtenerInformePorId(
            @Parameter(description = "ID del informe", required = true, example = "1")
            @PathVariable Long id) {
        log.debug("Obteniendo informe con ID: {}", id);
        InformeDTO informe = informeService.obtenerPorId(id);
        return ResponseEntity.ok(informe);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar informe", 
               description = "Actualiza los datos de un informe existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Informe actualizado exitosamente",
                    content = @Content(schema = @Schema(implementation = InformeDTO.class))),
        @ApiResponse(responseCode = "404", description = "Informe no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<InformeDTO> actualizarInforme(
            @Parameter(description = "ID del informe a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Nuevos datos del informe", required = true)
            @Valid @RequestBody InformeCreateRequest request) {
        log.info("Actualizando informe con ID: {}", id);
        InformeDTO informeActualizado = informeService.actualizarInforme(id, request);
        return ResponseEntity.ok(informeActualizado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar informe", 
               description = "Elimina un informe del sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Informe eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Informe no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> eliminarInforme(
            @Parameter(description = "ID del informe a eliminar", required = true, example = "1")
            @PathVariable Long id) {
        log.info("Eliminando informe con ID: {}", id);
        informeService.eliminarInforme(id);
        return ResponseEntity.noContent().build();
    }
}

