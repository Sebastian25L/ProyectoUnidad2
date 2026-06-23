package com.hotelreservas.controller;

import com.hotelreservas.dto.HabitacionDTO;
import com.hotelreservas.entity.Habitacion;
import com.hotelreservas.service.HabitacionService;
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
@RequestMapping("/api/habitaciones")
@RequiredArgsConstructor
@Tag(name = "Habitaciones", description = "Gestión de habitaciones del hotel")
public class HabitacionController {

    private final HabitacionService habitacionService;

    @GetMapping
    @Operation(summary = "Obtener todas las habitaciones",
               description = "Retorna la lista de habitaciones. Se puede filtrar por estado o tipo.")
    public ResponseEntity<List<HabitacionDTO>> obtenerTodas(
            @Parameter(description = "Filtrar por estado: disponible, ocupada, mantenimiento, reservada")
            @RequestParam(required = false) Habitacion.EstadoHabitacion estado,
            @Parameter(description = "Filtrar por tipo: Simple, Doble, Suite, Suite_Presidencial, Familiar")
            @RequestParam(required = false) Habitacion.TipoHabitacion tipo) {

        List<Habitacion> lista;
        if (estado != null) {
            lista = habitacionService.obtenerPorEstado(estado);
        } else if (tipo != null) {
            lista = habitacionService.obtenerPorTipo(tipo);
        } else {
            lista = habitacionService.obtenerTodas();
        }
        return ResponseEntity.ok(lista.stream()
                .map(HabitacionDTO::fromEntity)
                .collect(Collectors.toList()));
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Obtener habitaciones disponibles")
    public ResponseEntity<List<HabitacionDTO>> obtenerDisponibles() {
        return ResponseEntity.ok(habitacionService.obtenerDisponibles().stream()
                .map(HabitacionDTO::fromEntity)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener habitación por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Habitación encontrada"),
        @ApiResponse(responseCode = "404", description = "Habitación no encontrada")
    })
    public ResponseEntity<HabitacionDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(HabitacionDTO.fromEntity(habitacionService.obtenerPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Registrar nueva habitación",
               description = "El número de habitación debe ser único.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Habitación creada correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "409", description = "Número ya registrado")
    })
    public ResponseEntity<HabitacionDTO> crear(@Valid @RequestBody HabitacionDTO dto) {
        Habitacion creada = habitacionService.crear(dto.toEntity());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(HabitacionDTO.fromEntity(creada));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar habitación existente")
    public ResponseEntity<HabitacionDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody HabitacionDTO dto) {
        Habitacion actualizada = habitacionService.actualizar(id, dto.toEntity());
        return ResponseEntity.ok(HabitacionDTO.fromEntity(actualizada));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado de la habitación")
    public ResponseEntity<HabitacionDTO> cambiarEstado(
            @PathVariable Long id,
            @Parameter(description = "Nuevo estado: disponible, ocupada, mantenimiento, reservada")
            @RequestParam Habitacion.EstadoHabitacion estado) {
        return ResponseEntity.ok(HabitacionDTO.fromEntity(habitacionService.cambiarEstado(id, estado)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar habitación")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Habitación eliminada correctamente"),
        @ApiResponse(responseCode = "404", description = "Habitación no encontrada")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        habitacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
