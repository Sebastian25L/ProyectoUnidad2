package com.hotelreservas.service;

import com.hotelreservas.entity.Habitacion;
import com.hotelreservas.exception.BusinessException;
import com.hotelreservas.exception.ResourceNotFoundException;
import com.hotelreservas.repository.HabitacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HabitacionService {

    private final HabitacionRepository habitacionRepository;

    public List<Habitacion> obtenerTodas() {
        return habitacionRepository.findAll();
    }

    public List<Habitacion> obtenerDisponibles() {
        return habitacionRepository.findByEstado(Habitacion.EstadoHabitacion.disponible);
    }

    public List<Habitacion> obtenerPorEstado(Habitacion.EstadoHabitacion estado) {
        return habitacionRepository.findByEstado(estado);
    }

    public List<Habitacion> obtenerPorTipo(Habitacion.TipoHabitacion tipo) {
        return habitacionRepository.findByTipo(tipo);
    }

    public Habitacion obtenerPorId(Long id) {
        return habitacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Habitación con id " + id + " no encontrada"));
    }

    @Transactional
    public Habitacion crear(Habitacion habitacion) {
        if (habitacionRepository.findByNumero(habitacion.getNumero()).isPresent()) {
            throw new BusinessException(
                    "Ya existe una habitación con el número: " + habitacion.getNumero());
        }
        return habitacionRepository.save(habitacion);
    }

    @Transactional
    public Habitacion actualizar(Long id, Habitacion datos) {
        Habitacion existente = obtenerPorId(id);

        if (habitacionRepository.existsByNumeroAndIdNot(datos.getNumero(), id)) {
            throw new BusinessException(
                    "El número " + datos.getNumero() + " ya está en uso por otra habitación");
        }

        existente.setNumero(datos.getNumero());
        existente.setTipo(datos.getTipo());
        existente.setPiso(datos.getPiso());
        existente.setCapacidad(datos.getCapacidad());
        existente.setPrecioPorNoche(datos.getPrecioPorNoche());
        existente.setEstado(datos.getEstado());
        existente.setDescripcion(datos.getDescripcion());
        existente.setAmenidades(datos.getAmenidades());
        existente.setImagen(datos.getImagen());

        return habitacionRepository.save(existente);
    }

    @Transactional
    public Habitacion cambiarEstado(Long id, Habitacion.EstadoHabitacion estado) {
        Habitacion habitacion = obtenerPorId(id);
        habitacion.setEstado(estado);
        return habitacionRepository.save(habitacion);
    }

    @Transactional
    public void eliminar(Long id) {
        Habitacion habitacion = obtenerPorId(id);
        habitacionRepository.delete(habitacion);
    }
}
