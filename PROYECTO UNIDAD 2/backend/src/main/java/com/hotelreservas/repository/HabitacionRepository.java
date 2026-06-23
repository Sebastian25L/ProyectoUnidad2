package com.hotelreservas.repository;

import com.hotelreservas.entity.Habitacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HabitacionRepository extends JpaRepository<Habitacion, Long> {
    
    Optional<Habitacion> findByNumero(String numero);

    List<Habitacion> findByEstado(Habitacion.EstadoHabitacion estado);

    List<Habitacion> findByTipo(Habitacion.TipoHabitacion tipo);

    boolean existsByNumeroAndIdNot(String numero, Long id);

    List<Habitacion> findByEstadoAndCapacidadGreaterThanEqual(
            Habitacion.EstadoHabitacion estado, Integer capacidad);
}
