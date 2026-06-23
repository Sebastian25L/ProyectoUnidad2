package com.hotelreservas.dto;

import com.hotelreservas.entity.Reserva;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO para recibir y enviar datos de Reserva.
 * Simplifica el JSON de entrada/salida evitando referencias circulares
 * entre Reserva → Cliente → Reserva que ocurre con entidades JPA.
 */
@Data
@NoArgsConstructor
@Schema(description = "Datos de una reserva hotelera")
public class ReservaDTO {

    @Schema(description = "ID interno de la reserva", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Código único de la reserva (generado automáticamente)", accessMode = Schema.AccessMode.READ_ONLY)
    private String codigo;

    @NotNull(message = "El ID del cliente es obligatorio")
    @Schema(description = "ID del cliente que realiza la reserva", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long clienteId;

    @Schema(description = "Nombre completo del cliente (solo respuesta)", accessMode = Schema.AccessMode.READ_ONLY)
    private String clienteNombre;

    @NotNull(message = "El ID de la habitación es obligatorio")
    @Schema(description = "ID de la habitación a reservar", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long habitacionId;

    @Schema(description = "Número de habitación (solo respuesta)", accessMode = Schema.AccessMode.READ_ONLY)
    private String habitacionNumero;

    @Schema(description = "Tipo de habitación (solo respuesta)", accessMode = Schema.AccessMode.READ_ONLY)
    private String habitacionTipo;

    @NotNull(message = "La fecha de ingreso es obligatoria")
    @Schema(description = "Fecha de check-in", example = "2026-07-10", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fechaIngreso;

    @NotNull(message = "La fecha de salida es obligatoria")
    @Schema(description = "Fecha de check-out (debe ser posterior al ingreso)", example = "2026-07-13", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fechaSalida;

    @Schema(description = "Cantidad de noches (calculado automáticamente)", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer noches;

    @Schema(description = "Precio total (calculado automáticamente)", accessMode = Schema.AccessMode.READ_ONLY)
    private Double precioTotal;

    @Schema(description = "Estado de la reserva", example = "pendiente")
    private Reserva.EstadoReserva estado;

    @Schema(description = "Observaciones o notas adicionales", example = "Solicita cama extra")
    private String observaciones;

    @Schema(description = "Fecha en que se creó la reserva", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate fechaCreacion;

    /**
     * Convierte entidad → DTO.
     * Usa los getters de las relaciones para evitar problemas
     * de lazy loading al serializar a JSON.
     */
    public static ReservaDTO fromEntity(Reserva r) {
        ReservaDTO dto = new ReservaDTO();
        dto.setId(r.getId());
        dto.setCodigo(r.getCodigo());
        dto.setClienteId(r.getCliente().getId());
        dto.setClienteNombre(r.getCliente().getNombre() + " " + r.getCliente().getApellido());
        dto.setHabitacionId(r.getHabitacion().getId());
        dto.setHabitacionNumero(r.getHabitacion().getNumero());
        dto.setHabitacionTipo(r.getHabitacion().getTipo().name());
        dto.setFechaIngreso(r.getFechaIngreso());
        dto.setFechaSalida(r.getFechaSalida());
        dto.setNoches(r.getNoches());
        dto.setPrecioTotal(r.getPrecioTotal());
        dto.setEstado(r.getEstado());
        dto.setObservaciones(r.getObservaciones());
        dto.setFechaCreacion(r.getFechaCreacion());
        return dto;
    }
}
