package com.hotelreservas.service;

import com.hotelreservas.dto.ReservaDTO;
import com.hotelreservas.entity.Cliente;
import com.hotelreservas.entity.Habitacion;
import com.hotelreservas.entity.Reserva;
import com.hotelreservas.exception.BusinessException;
import com.hotelreservas.exception.ResourceNotFoundException;
import com.hotelreservas.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final ClienteService clienteService;
    private final HabitacionService habitacionService;

    public List<Reserva> obtenerTodas() {
        return reservaRepository.findAll();
    }

    public List<Reserva> obtenerPorEstado(Reserva.EstadoReserva estado) {
        return reservaRepository.findByEstado(estado);
    }

    public List<Reserva> obtenerPorCliente(Long clienteId) {
        return reservaRepository.findByClienteId(clienteId);
    }

    public List<Reserva> actividadHoy() {
        return reservaRepository.findActividadHoy(LocalDate.now());
    }

    public Double ingresosTotales() {
        return reservaRepository.calcularIngresosTotales();
    }

    public Reserva obtenerPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reserva con id " + id + " no encontrada"));
    }

    @Transactional
    public Reserva crear(Reserva reserva) {
        // Validar que la fecha de salida sea posterior al ingreso
        if (!reserva.getFechaSalida().isAfter(reserva.getFechaIngreso())) {
            throw new BusinessException(
                    "La fecha de salida debe ser posterior a la fecha de ingreso");
        }

        // Verificar que el cliente existe
        Cliente cliente = clienteService.obtenerPorId(reserva.getCliente().getId());
        if (cliente.getEstado() == Cliente.EstadoCliente.inactivo) {
            throw new BusinessException("El cliente está inactivo y no puede realizar reservas");
        }

        // Verificar que la habitación existe y está disponible
        Habitacion habitacion = habitacionService.obtenerPorId(reserva.getHabitacion().getId());
        if (habitacion.getEstado() != Habitacion.EstadoHabitacion.disponible) {
            throw new BusinessException(
                    "La habitación " + habitacion.getNumero() + " no está disponible");
        }

        // Verificar conflictos de fechas
        List<Reserva> conflictos = reservaRepository.findConflictos(
                habitacion.getId(), reserva.getFechaIngreso(), reserva.getFechaSalida());
        if (!conflictos.isEmpty()) {
            throw new BusinessException(
                    "La habitación ya tiene una reserva en ese rango de fechas");
        }

        // Calcular noches y precio
        long noches = ChronoUnit.DAYS.between(reserva.getFechaIngreso(), reserva.getFechaSalida());
        reserva.setNoches((int) noches);
        reserva.setPrecioTotal(noches * habitacion.getPrecioPorNoche());
        reserva.setCliente(cliente);
        reserva.setHabitacion(habitacion);
        reserva.setFechaCreacion(LocalDate.now());

        // Generar código único
        Reserva saved = reservaRepository.save(reserva);
        saved.setCodigo("RES-" + LocalDate.now().getYear() + "-" +
                String.format("%03d", saved.getId()));

        // Cambiar estado habitación a reservada
        habitacionService.cambiarEstado(habitacion.getId(), Habitacion.EstadoHabitacion.reservada);

        // Actualizar total de reservas del cliente
        cliente.setTotalReservas(cliente.getTotalReservas() + 1);

        return reservaRepository.save(saved);
    }

    /**
     * Crea una reserva a partir de un ReservaDTO (usado por el controller REST).
     */
    @Transactional
    public Reserva crearDesdeDTO(ReservaDTO dto) {
        if (dto.getFechaSalida() == null || dto.getFechaIngreso() == null) {
            throw new BusinessException("Las fechas de ingreso y salida son obligatorias");
        }
        if (!dto.getFechaSalida().isAfter(dto.getFechaIngreso())) {
            throw new BusinessException("La fecha de salida debe ser posterior a la fecha de ingreso");
        }

        Cliente cliente = clienteService.obtenerPorId(dto.getClienteId());
        if (cliente.getEstado() == Cliente.EstadoCliente.inactivo) {
            throw new BusinessException("El cliente está inactivo y no puede realizar reservas");
        }

        Habitacion habitacion = habitacionService.obtenerPorId(dto.getHabitacionId());
        if (habitacion.getEstado() != Habitacion.EstadoHabitacion.disponible) {
            throw new BusinessException("La habitación " + habitacion.getNumero() + " no está disponible");
        }

        List<Reserva> conflictos = reservaRepository.findConflictos(
                habitacion.getId(), dto.getFechaIngreso(), dto.getFechaSalida());
        if (!conflictos.isEmpty()) {
            throw new BusinessException("La habitación ya tiene una reserva en ese rango de fechas");
        }

        long noches = ChronoUnit.DAYS.between(dto.getFechaIngreso(), dto.getFechaSalida());
        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);
        reserva.setHabitacion(habitacion);
        reserva.setFechaIngreso(dto.getFechaIngreso());
        reserva.setFechaSalida(dto.getFechaSalida());
        reserva.setNoches((int) noches);
        reserva.setPrecioTotal(noches * habitacion.getPrecioPorNoche());
        reserva.setEstado(dto.getEstado() != null ? dto.getEstado() : Reserva.EstadoReserva.pendiente);
        reserva.setObservaciones(dto.getObservaciones());
        reserva.setFechaCreacion(LocalDate.now());

        Reserva saved = reservaRepository.save(reserva);
        saved.setCodigo("RES-" + LocalDate.now().getYear() + "-" + String.format("%03d", saved.getId()));

        habitacionService.cambiarEstado(habitacion.getId(), Habitacion.EstadoHabitacion.reservada);
        cliente.setTotalReservas(cliente.getTotalReservas() + 1);

        return reservaRepository.save(saved);
    }

    @Transactional
    public Reserva actualizar(Long id, Reserva datos) {
        Reserva existente = obtenerPorId(id);

        if (!datos.getFechaSalida().isAfter(datos.getFechaIngreso())) {
            throw new BusinessException(
                    "La fecha de salida debe ser posterior a la fecha de ingreso");
        }

        existente.setFechaIngreso(datos.getFechaIngreso());
        existente.setFechaSalida(datos.getFechaSalida());
        existente.setEstado(datos.getEstado());
        existente.setObservaciones(datos.getObservaciones());

        long noches = ChronoUnit.DAYS.between(
                existente.getFechaIngreso(), existente.getFechaSalida());
        existente.setNoches((int) noches);
        existente.setPrecioTotal(noches * existente.getHabitacion().getPrecioPorNoche());

        return reservaRepository.save(existente);
    }

    /**
     * Actualiza una reserva a partir de un ReservaDTO (usado por el controller REST).
     */
    @Transactional
    public Reserva actualizarDesdeDTO(Long id, ReservaDTO dto) {
        Reserva existente = obtenerPorId(id);

        if (dto.getFechaSalida() == null || dto.getFechaIngreso() == null) {
            throw new BusinessException("Las fechas de ingreso y salida son obligatorias");
        }
        if (!dto.getFechaSalida().isAfter(dto.getFechaIngreso())) {
            throw new BusinessException("La fecha de salida debe ser posterior a la fecha de ingreso");
        }

        existente.setFechaIngreso(dto.getFechaIngreso());
        existente.setFechaSalida(dto.getFechaSalida());
        if (dto.getEstado() != null) {
            existente.setEstado(dto.getEstado());
        }
        existente.setObservaciones(dto.getObservaciones());

        long noches = ChronoUnit.DAYS.between(dto.getFechaIngreso(), dto.getFechaSalida());
        existente.setNoches((int) noches);
        existente.setPrecioTotal(noches * existente.getHabitacion().getPrecioPorNoche());

        return reservaRepository.save(existente);
    }

    @Transactional
    public Reserva cambiarEstado(Long id, Reserva.EstadoReserva estado) {
        Reserva reserva = obtenerPorId(id);
        reserva.setEstado(estado);

        // Si se cancela o completa, liberar la habitación
        if (estado == Reserva.EstadoReserva.cancelada ||
            estado == Reserva.EstadoReserva.completada) {
            habitacionService.cambiarEstado(
                    reserva.getHabitacion().getId(),
                    Habitacion.EstadoHabitacion.disponible);
        }
        // Si pasa a en_curso, marcar como ocupada
        if (estado == Reserva.EstadoReserva.en_curso) {
            habitacionService.cambiarEstado(
                    reserva.getHabitacion().getId(),
                    Habitacion.EstadoHabitacion.ocupada);
        }

        return reservaRepository.save(reserva);
    }

    @Transactional
    public void eliminar(Long id) {
        Reserva reserva = obtenerPorId(id);
        // Liberar habitación al eliminar
        if (reserva.getEstado() != Reserva.EstadoReserva.cancelada &&
            reserva.getEstado() != Reserva.EstadoReserva.completada) {
            habitacionService.cambiarEstado(
                    reserva.getHabitacion().getId(),
                    Habitacion.EstadoHabitacion.disponible);
        }
        reservaRepository.delete(reserva);
    }
}
