package com.hotelreservas.dto;

import com.hotelreservas.entity.Habitacion;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para recibir y enviar datos de Habitacion.
 */
@Data
@NoArgsConstructor
public class HabitacionDTO {

    private Long id;

    @NotBlank(message = "El número de habitación es obligatorio")
    @Size(min = 1, max = 10)
    private String numero;

    @NotNull(message = "El tipo es obligatorio")
    private Habitacion.TipoHabitacion tipo;

    @NotNull(message = "El piso es obligatorio")
    @Min(value = 1, message = "El piso debe ser mínimo 1")
    private Integer piso;

    @NotNull(message = "La capacidad es obligatoria")
    @Min(value = 1, message = "Capacidad mínima: 1")
    @Max(value = 10, message = "Capacidad máxima: 10")
    private Integer capacidad;

    @NotNull(message = "El precio por noche es obligatorio")
    @DecimalMin(value = "1.0", message = "El precio debe ser mayor a 0")
    private Double precioPorNoche;

    private Habitacion.EstadoHabitacion estado;
    private String descripcion;
    private String amenidades;
    private String imagen;

    public static HabitacionDTO fromEntity(Habitacion h) {
        HabitacionDTO dto = new HabitacionDTO();
        dto.setId(h.getId());
        dto.setNumero(h.getNumero());
        dto.setTipo(h.getTipo());
        dto.setPiso(h.getPiso());
        dto.setCapacidad(h.getCapacidad());
        dto.setPrecioPorNoche(h.getPrecioPorNoche());
        dto.setEstado(h.getEstado());
        dto.setDescripcion(h.getDescripcion());
        dto.setAmenidades(h.getAmenidades());
        dto.setImagen(h.getImagen());
        return dto;
    }

    public Habitacion toEntity() {
        Habitacion h = new Habitacion();
        h.setNumero(this.numero);
        h.setTipo(this.tipo);
        h.setPiso(this.piso);
        h.setCapacidad(this.capacidad);
        h.setPrecioPorNoche(this.precioPorNoche);
        h.setEstado(this.estado != null ? this.estado : Habitacion.EstadoHabitacion.disponible);
        h.setDescripcion(this.descripcion);
        h.setAmenidades(this.amenidades);
        h.setImagen(this.imagen);
        return h;
    }
}
