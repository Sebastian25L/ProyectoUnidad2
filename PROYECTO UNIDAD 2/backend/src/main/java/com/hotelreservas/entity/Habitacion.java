package com.hotelreservas.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "habitaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Habitacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El número de habitación es obligatorio")
    @Size(min = 1, max = 10, message = "El número debe tener entre 1 y 10 caracteres")
    @Column(nullable = false, unique = true, length = 10)
    private String numero;

    @NotNull(message = "El tipo de habitación es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoHabitacion tipo;

    @NotNull(message = "El piso es obligatorio")
    @Min(value = 1, message = "El piso debe ser mínimo 1")
    @Column(nullable = false)
    private Integer piso;

    @NotNull(message = "La capacidad es obligatoria")
    @Min(value = 1, message = "La capacidad debe ser mínimo 1")
    @Max(value = 10, message = "La capacidad no puede superar 10 personas")
    @Column(nullable = false)
    private Integer capacidad;

    @NotNull(message = "El precio por noche es obligatorio")
    @DecimalMin(value = "1.0", message = "El precio debe ser mayor a 0")
    @Column(name = "precio_por_noche", nullable = false)
    private Double precioPorNoche;

    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoHabitacion estado = EstadoHabitacion.disponible;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(columnDefinition = "TEXT")
    private String amenidades;

    @Column(length = 500)
    private String imagen;

    public enum TipoHabitacion {
        Simple, Doble, Suite, Suite_Presidencial, Familiar
    }

    public enum EstadoHabitacion {
        disponible, ocupada, mantenimiento, reservada
    }
}
