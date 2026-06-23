package com.hotelreservas.repository;

import com.hotelreservas.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    Optional<Reserva> findByCodigo(String codigo);

    List<Reserva> findByClienteId(Long clienteId);

    List<Reserva> findByHabitacionId(Long habitacionId);

    List<Reserva> findByEstado(Reserva.EstadoReserva estado);

    @Query("SELECT r FROM Reserva r WHERE r.habitacion.id = :habId " +
           "AND r.estado NOT IN ('cancelada', 'completada') " +
           "AND r.fechaIngreso < :salida AND r.fechaSalida > :ingreso")
    List<Reserva> findConflictos(
            @Param("habId") Long habitacionId,
            @Param("ingreso") LocalDate fechaIngreso,
            @Param("salida") LocalDate fechaSalida);

    // Reservas de hoy (check-in o check-out)
    @Query("SELECT r FROM Reserva r WHERE r.fechaIngreso = :hoy OR r.fechaSalida = :hoy")
    List<Reserva> findActividadHoy(@Param("hoy") LocalDate hoy);

    // Ingresos totales (excluyendo canceladas)
    @Query("SELECT COALESCE(SUM(r.precioTotal), 0) FROM Reserva r WHERE r.estado != 'cancelada'")
    Double calcularIngresosTotales();
}
