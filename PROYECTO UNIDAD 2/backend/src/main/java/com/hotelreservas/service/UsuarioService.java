package com.hotelreservas.service;

import com.hotelreservas.dto.UsuarioDTO;
import com.hotelreservas.entity.Usuario;
import com.hotelreservas.exception.BusinessException;
import com.hotelreservas.exception.ResourceNotFoundException;
import com.hotelreservas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    public List<Usuario> obtenerPorRol(Usuario.RolUsuario rol) {
        return usuarioRepository.findByRol(rol);
    }

    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario con id " + id + " no encontrado"));
    }

    /**
     * Login simulado: verifica usuario + password.
     * Devuelve el UsuarioDTO sin contraseña.
     */
    public UsuarioDTO login(String usuario, String password) {
        Usuario found = usuarioRepository
                .findByUsuarioAndPassword(usuario, password)
                .orElseThrow(() -> new BusinessException(
                        "Credenciales incorrectas"));

        if (!found.getActivo()) {
            throw new BusinessException("El usuario está inactivo");
        }

        return UsuarioDTO.fromEntity(found);
    }

    @Transactional
    public Usuario crear(Usuario usuario) {
        if (usuarioRepository.findByUsuario(usuario.getUsuario()).isPresent()) {
            throw new BusinessException(
                    "El nombre de usuario '" + usuario.getUsuario() + "' ya está en uso");
        }
        if (usuarioRepository.findByCorreo(usuario.getCorreo()).isPresent()) {
            throw new BusinessException(
                    "El correo '" + usuario.getCorreo() + "' ya está registrado");
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario actualizar(Long id, Usuario datos) {
        Usuario existente = obtenerPorId(id);

        if (usuarioRepository.existsByUsuarioAndIdNot(datos.getUsuario(), id)) {
            throw new BusinessException(
                    "El nombre de usuario '" + datos.getUsuario() + "' ya está en uso");
        }
        if (usuarioRepository.existsByCorreoAndIdNot(datos.getCorreo(), id)) {
            throw new BusinessException(
                    "El correo '" + datos.getCorreo() + "' ya está en uso");
        }

        existente.setNombre(datos.getNombre());
        existente.setUsuario(datos.getUsuario());
        existente.setCorreo(datos.getCorreo());
        existente.setRol(datos.getRol());
        existente.setActivo(datos.getActivo());

        // Solo actualiza contraseña si se envía una nueva
        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
            existente.setPassword(datos.getPassword());
        }

        return usuarioRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = obtenerPorId(id);
        usuarioRepository.delete(usuario);
    }

    @Transactional
    public Usuario cambiarEstado(Long id) {
        Usuario usuario = obtenerPorId(id);
        usuario.setActivo(!usuario.getActivo());
        return usuarioRepository.save(usuario);
    }
}
