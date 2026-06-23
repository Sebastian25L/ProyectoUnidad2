package com.hotelreservas.dto;

import com.hotelreservas.entity.Usuario;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para recibir y enviar datos de Usuario.
 * NUNCA expone la contraseña en las respuestas.
 */
@Data
@NoArgsConstructor
public class UsuarioDTO {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100)
    private String nombre;

    @NotBlank(message = "El usuario es obligatorio")
    @Size(min = 3, max = 50)
    private String usuario;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    private String correo;

    // La contraseña solo se usa para crear/actualizar, nunca se devuelve
    @Size(min = 6, message = "La contraseña debe tener mínimo 6 caracteres")
    private String password;

    private Usuario.RolUsuario rol;
    private Boolean activo;

    // fromEntity NO incluye password en la respuesta
    public static UsuarioDTO fromEntity(Usuario u) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(u.getId());
        dto.setNombre(u.getNombre());
        dto.setUsuario(u.getUsuario());
        dto.setCorreo(u.getCorreo());
        // password = null intencionalmente
        dto.setRol(u.getRol());
        dto.setActivo(u.getActivo());
        return dto;
    }

    public Usuario toEntity() {
        Usuario u = new Usuario();
        u.setNombre(this.nombre);
        u.setUsuario(this.usuario);
        u.setCorreo(this.correo);
        u.setPassword(this.password);
        u.setRol(this.rol != null ? this.rol : Usuario.RolUsuario.recepcionista);
        u.setActivo(this.activo != null ? this.activo : true);
        return u;
    }
}
