package com.hotelreservas.controller;

import com.hotelreservas.dto.ClienteDTO;
import com.hotelreservas.entity.Cliente;
import com.hotelreservas.service.ClienteService;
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
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "Gestión de clientes del hotel")
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    @Operation(summary = "Obtener todos los clientes",
               description = "Retorna la lista completa de clientes. Puede filtrarse por estado.")
    @ApiResponse(responseCode = "200", description = "Lista de clientes obtenida correctamente")
    public ResponseEntity<List<ClienteDTO>> obtenerTodos(
            @Parameter(description = "Filtrar por estado: activo o inactivo")
            @RequestParam(required = false) Cliente.EstadoCliente estado) {

        List<Cliente> lista = (estado != null)
                ? clienteService.obtenerPorEstado(estado)
                : clienteService.obtenerTodos();

        return ResponseEntity.ok(lista.stream()
                .map(ClienteDTO::fromEntity)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cliente por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    public ResponseEntity<ClienteDTO> obtenerPorId(
            @Parameter(description = "ID del cliente") @PathVariable Long id) {
        return ResponseEntity.ok(ClienteDTO.fromEntity(clienteService.obtenerPorId(id)));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar clientes por nombre o apellido")
    public ResponseEntity<List<ClienteDTO>> buscar(
            @Parameter(description = "Término de búsqueda")
            @RequestParam String termino) {
        return ResponseEntity.ok(clienteService.buscar(termino).stream()
                .map(ClienteDTO::fromEntity)
                .collect(Collectors.toList()));
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo cliente",
               description = "Crea un nuevo cliente. El email y documento deben ser únicos.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Cliente creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "409", description = "Email o documento ya registrado")
    })
    public ResponseEntity<ClienteDTO> crear(@Valid @RequestBody ClienteDTO dto) {
        Cliente creado = clienteService.crear(dto.toEntity());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ClienteDTO.fromEntity(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cliente existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cliente actualizado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado"),
        @ApiResponse(responseCode = "409", description = "Email ya en uso")
    })
    public ResponseEntity<ClienteDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ClienteDTO dto) {
        Cliente actualizado = clienteService.actualizar(id, dto.toEntity());
        return ResponseEntity.ok(ClienteDTO.fromEntity(actualizado));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado del cliente (activo/inactivo)")
    public ResponseEntity<ClienteDTO> cambiarEstado(@PathVariable Long id) {
        return ResponseEntity.ok(ClienteDTO.fromEntity(clienteService.cambiarEstado(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cliente")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Cliente eliminado correctamente"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
