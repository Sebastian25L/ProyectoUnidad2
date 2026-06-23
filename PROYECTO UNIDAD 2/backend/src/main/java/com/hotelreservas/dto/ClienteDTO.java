package com.hotelreservas.dto;

import com.hotelreservas.entity.Cliente;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO para recibir y enviar datos de Cliente.
 * Evita exponer directamente la entidad JPA en la API.
 */
@Data
@NoArgsConstructor
public class ClienteDTO {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    private String apellido;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    private String email;

    @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
    private String telefono;

    @NotBlank(message = "El documento es obligatorio")
    @Size(min = 6, max = 20, message = "El documento debe tener entre 6 y 20 caracteres")
    private String documento;

    @NotNull(message = "El tipo de documento es obligatorio")
    private Cliente.TipoDocumento tipoDocumento;

    @Size(max = 80)
    private String nacionalidad;

    private Cliente.EstadoCliente estado;
    private LocalDate fechaRegistro;
    private Integer totalReservas;

    // Convierte entidad → DTO
    public static ClienteDTO fromEntity(Cliente c) {
        ClienteDTO dto = new ClienteDTO();
        dto.setId(c.getId());
        dto.setNombre(c.getNombre());
        dto.setApellido(c.getApellido());
        dto.setEmail(c.getEmail());
        dto.setTelefono(c.getTelefono());
        dto.setDocumento(c.getDocumento());
        dto.setTipoDocumento(c.getTipoDocumento());
        dto.setNacionalidad(c.getNacionalidad());
        dto.setEstado(c.getEstado());
        dto.setFechaRegistro(c.getFechaRegistro());
        dto.setTotalReservas(c.getTotalReservas());
        return dto;
    }

    // Convierte DTO → entidad
    public Cliente toEntity() {
        Cliente c = new Cliente();
        c.setNombre(this.nombre);
        c.setApellido(this.apellido);
        c.setEmail(this.email);
        c.setTelefono(this.telefono);
        c.setDocumento(this.documento);
        c.setTipoDocumento(this.tipoDocumento);
        c.setNacionalidad(this.nacionalidad);
        c.setEstado(this.estado != null ? this.estado : Cliente.EstadoCliente.activo);
        return c;
    }
}
