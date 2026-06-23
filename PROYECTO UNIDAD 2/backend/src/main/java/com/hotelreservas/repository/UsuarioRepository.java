package com.hotelreservas.repository;

import com.hotelreservas.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsuario(String usuario);

    Optional<Usuario> findByCorreo(String correo);

    List<Usuario> findByRol(Usuario.RolUsuario rol);

    Optional<Usuario> findByUsuarioAndPassword(String usuario, String password);

    boolean existsByUsuarioAndIdNot(String usuario, Long id);
    
    boolean existsByCorreoAndIdNot(String correo, Long id);
}
