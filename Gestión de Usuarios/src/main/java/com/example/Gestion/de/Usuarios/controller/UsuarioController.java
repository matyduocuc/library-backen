package com.example.Gestion.de.Usuarios.controller;

import com.example.Gestion.de.Usuarios.dto.UsuarioCreateRequest;
import com.example.Gestion.de.Usuarios.dto.UsuarioDTO;
import com.example.Gestion.de.Usuarios.dto.PageResponseDTO;
import com.example.Gestion.de.Usuarios.service.UsuarioService;
import com.example.Gestion.de.Usuarios.util.UuidConverter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "API para gestión de usuarios")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    @Operation(summary = "Crear usuario", description = "Crea un nuevo usuario en el sistema")
    public ResponseEntity<UsuarioDTO> crearUsuario(@Valid @RequestBody UsuarioCreateRequest request) {
        UsuarioDTO usuarioCreado = usuarioService.crearUsuario(request);
        return ResponseEntity.ok(usuarioCreado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USUARIO') and @usuarioServiceImpl.getUsuarioEntity(@uuidConverter.uuidStringToLong(#id)).email == authentication.principal.username)")
    @Operation(summary = "Actualizar usuario", description = "Actualiza los datos de un usuario")
    public ResponseEntity<UsuarioDTO> actualizarUsuario(
            @Parameter(description = "ID del usuario (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String id, 
            @Valid @RequestBody UsuarioCreateRequest request) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        UsuarioDTO usuarioActualizado = usuarioService.actualizarUsuario(idLong, request);
        return ResponseEntity.ok(usuarioActualizado);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar usuario", description = "Elimina un usuario (desactiva)")
    public ResponseEntity<Void> eliminarUsuario(
            @Parameter(description = "ID del usuario (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String id) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        usuarioService.eliminarUsuario(idLong);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USUARIO') and @usuarioServiceImpl.getUsuarioEntity(@uuidConverter.uuidStringToLong(#id)).email == authentication.principal.username)")
    @Operation(summary = "Obtener usuario por ID", description = "Obtiene los datos de un usuario por su ID")
    public ResponseEntity<UsuarioDTO> obtenerUsuarioPorId(
            @Parameter(description = "ID del usuario (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String id) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        UsuarioDTO usuario = usuarioService.obtenerUsuarioPorId(idLong);
        return ResponseEntity.ok(usuario);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar usuarios", description = "Obtiene la lista paginada de todos los usuarios activos")
    public ResponseEntity<PageResponseDTO<UsuarioDTO>> obtenerTodosLosUsuarios(
            @Parameter(description = "Número de página (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Tamaño de página", example = "20")
            @RequestParam(defaultValue = "20") Integer pageSize) {
        PageResponseDTO<UsuarioDTO> usuarios = usuarioService.obtenerTodosLosUsuariosPaginado(page, pageSize);
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/email/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener usuario por email", description = "Obtiene un usuario por su email")
    public ResponseEntity<UsuarioDTO> obtenerUsuarioPorEmail(@PathVariable String email) {
        UsuarioDTO usuario = usuarioService.obtenerUsuarioPorEmail(email);
        return ResponseEntity.ok(usuario);
    }

    @GetMapping("/rut/{rut}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener usuario por RUT", description = "Obtiene un usuario por su RUT")
    public ResponseEntity<UsuarioDTO> obtenerUsuarioPorRut(@PathVariable String rut) {
        UsuarioDTO usuario = usuarioService.obtenerUsuarioPorRut(rut);
        return ResponseEntity.ok(usuario);
    }

    @GetMapping("/rol/{rol}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener usuarios por rol", description = "Obtiene usuarios por rol específico")
    public ResponseEntity<List<UsuarioDTO>> obtenerUsuariosPorRol(@PathVariable String rol) {
        List<UsuarioDTO> usuarios = usuarioService.obtenerUsuariosPorRol(rol);
        return ResponseEntity.ok(usuarios);
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activar usuario", description = "Activa un usuario previamente desactivado")
    public ResponseEntity<Void> activarUsuario(
            @Parameter(description = "ID del usuario (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String id) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        usuarioService.activarUsuario(idLong);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar usuario", description = "Desactiva un usuario")
    public ResponseEntity<Void> desactivarUsuario(
            @Parameter(description = "ID del usuario (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable String id) {
        Long idLong = UuidConverter.uuidStringToLong(id);
        if (idLong == null) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        usuarioService.desactivarUsuario(idLong);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener mi perfil", description = "Obtiene los datos del usuario autenticado")
    public ResponseEntity<UsuarioDTO> obtenerMiPerfil() {
        // Este endpoint debería implementarse para obtener el usuario actual
        // Por ahora retornamos un mensaje de que está en desarrollo
        throw new RuntimeException("Endpoint en desarrollo");
    }
}