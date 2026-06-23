package com.hotelreservas.controller;

import com.hotelreservas.dto.ReservaDTO;
import com.hotelreservas.entity.Reserva;
import com.hotelreservas.service.ReservaService;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
@Tag(name = "Reservas", description = "Gestión de reservas hoteleras")
public class ReservaController {

    private final ReservaService reservaService;

    @GetMapping
    @Operation(summary = "Obtener todas las reservas",
            description = "Puede filtrarse por estado o por cliente.")
    public ResponseEntity<List<ReservaDTO>> obtenerTodas(
            @Parameter(description = "Filtrar por estado: pendiente, confirmada, en_curso, completada, cancelada")
            @RequestParam(required = false) Reserva.EstadoReserva estado,
            @Parameter(description = "Filtrar por ID de cliente")
            @RequestParam(required = false) Long clienteId) {

        List<Reserva> lista;
        if (estado != null) {
            lista = reservaService.obtenerPorEstado(estado);
        } else if (clienteId != null) {
            lista = reservaService.obtenerPorCliente(clienteId);
        } else {
            lista = reservaService.obtenerTodas();
        }
        return ResponseEntity.ok(lista.stream().map(ReservaDTO::fromEntity).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener reserva por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reserva encontrada"),
        @ApiResponse(responseCode = "404", description = "Reserva no encontrada")
    })
    public ResponseEntity<ReservaDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ReservaDTO.fromEntity(reservaService.obtenerPorId(id)));
    }

    @GetMapping("/hoy")
    @Operation(summary = "Obtener actividad del día",
               description = "Retorna reservas con check-in o check-out hoy")
    public ResponseEntity<List<ReservaDTO>> actividadHoy() {
        return ResponseEntity.ok(
            reservaService.actividadHoy().stream()
                .map(ReservaDTO::fromEntity)
                .collect(Collectors.toList())
        );
    }

    @GetMapping("/ingresos")
    @Operation(summary = "Obtener ingresos totales",
               description = "Suma de precio_total de todas las reservas no canceladas")
    public ResponseEntity<Map<String, Double>> ingresosTotales() {
        Map<String, Double> respuesta = new HashMap<>();
        respuesta.put("ingresosTotales", reservaService.ingresosTotales());
        return ResponseEntity.ok(respuesta);
    }

    @PostMapping
    @Operation(summary = "Crear nueva reserva",
               description = "Valida disponibilidad de habitación y conflictos de fechas. Enviar clienteId y habitacionId.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Reserva creada correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "409", description = "Habitación no disponible o conflicto de fechas")
    })
    public ResponseEntity<ReservaDTO> crear(@Valid @RequestBody ReservaDTO dto) {
        Reserva creada = reservaService.crearDesdeDTO(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ReservaDTO.fromEntity(creada));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar reserva existente",
               description = "Permite cambiar fechas, estado y observaciones.")
    public ResponseEntity<ReservaDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ReservaDTO dto) {
        Reserva actualizada = reservaService.actualizarDesdeDTO(id, dto);
        return ResponseEntity.ok(ReservaDTO.fromEntity(actualizada));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado de la reserva",
               description = "Al cancelar o completar, libera la habitación automáticamente.")
    public ResponseEntity<ReservaDTO> cambiarEstado(
            @PathVariable Long id,
            @Parameter(description = "Nuevo estado: pendiente, confirmada, en_curso, completada, cancelada")
            @RequestParam Reserva.EstadoReserva estado) {
        return ResponseEntity.ok(ReservaDTO.fromEntity(reservaService.cambiarEstado(id, estado)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar reserva")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Reserva eliminada correctamente"),
        @ApiResponse(responseCode = "404", description = "Reserva no encontrada")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        reservaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
