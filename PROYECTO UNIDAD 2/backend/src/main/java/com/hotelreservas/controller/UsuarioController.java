package com.hotelreservas.controller;

import com.hotelreservas.dto.UsuarioDTO;
import com.hotelreservas.entity.Usuario;
import com.hotelreservas.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de usuarios del sistema (admin, recepcionista, cliente)")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Obtener todos los usuarios",
               description = "Retorna la lista de usuarios sin exponer contraseñas.")
    public ResponseEntity<List<UsuarioDTO>> obtenerTodos(
            @Parameter(description = "Filtrar por rol: admin, recepcionista, cliente")
            @RequestParam(required = false) Usuario.RolUsuario rol) {

        List<Usuario> usuarios = (rol != null)
                ? usuarioService.obtenerPorRol(rol)
                : usuarioService.obtenerTodos();

        List<UsuarioDTO> dtos = usuarios.stream()
                .map(UsuarioDTO::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UsuarioDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(UsuarioDTO.fromEntity(usuarioService.obtenerPorId(id)));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión",
               description = "Valida usuario y contraseña. Devuelve datos del usuario sin contraseña.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login exitoso"),
        @ApiResponse(responseCode = "409", description = "Credenciales incorrectas o usuario inactivo")
    })
    public ResponseEntity<UsuarioDTO> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Credenciales de acceso")
            @RequestBody LoginRequest request) {
        return ResponseEntity.ok(usuarioService.login(request.usuario(), request.password()));
    }

    @PostMapping
    @Operation(summary = "Crear nuevo usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "409", description = "Usuario o correo ya en uso")
    })
    public ResponseEntity<UsuarioDTO> crear(@Valid @RequestBody UsuarioDTO dto) {
        Usuario creado = usuarioService.crear(dto.toEntity());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UsuarioDTO.fromEntity(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario existente")
    public ResponseEntity<UsuarioDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioDTO dto) {
        Usuario actualizado = usuarioService.actualizar(id, dto.toEntity());
        return ResponseEntity.ok(UsuarioDTO.fromEntity(actualizado));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Activar o desactivar usuario")
    public ResponseEntity<UsuarioDTO> cambiarEstado(@PathVariable Long id) {
        return ResponseEntity.ok(UsuarioDTO.fromEntity(usuarioService.cambiarEstado(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Record interno para el body del login
    public record LoginRequest(String usuario, String password) {}
}
