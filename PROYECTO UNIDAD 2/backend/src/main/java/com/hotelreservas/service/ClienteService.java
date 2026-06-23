package com.hotelreservas.service;

import com.hotelreservas.entity.Cliente;
import com.hotelreservas.exception.BusinessException;
import com.hotelreservas.exception.ResourceNotFoundException;
import com.hotelreservas.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public List<Cliente> obtenerTodos() {
        return clienteRepository.findAll();
    }

    public List<Cliente> obtenerPorEstado(Cliente.EstadoCliente estado) {
        return clienteRepository.findByEstado(estado);
    }

    public List<Cliente> buscar(String termino) {
        return clienteRepository
                .findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(termino, termino);
    }

    public Cliente obtenerPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente con id " + id + " no encontrado"));
    }

    @Transactional
    public Cliente crear(Cliente cliente) {
        // Validar email único
        if (clienteRepository.findByEmail(cliente.getEmail()).isPresent()) {
            throw new BusinessException(
                    "Ya existe un cliente registrado con el email: " + cliente.getEmail());
        }
        // Validar documento único
        if (clienteRepository.findByDocumento(cliente.getDocumento()).isPresent()) {
            throw new BusinessException(
                    "Ya existe un cliente registrado con el documento: " + cliente.getDocumento());
        }
        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente actualizar(Long id, Cliente datos) {
        Cliente existente = obtenerPorId(id);

        // Validar email no duplicado en otro cliente
        if (clienteRepository.existsByEmailAndIdNot(datos.getEmail(), id)) {
            throw new BusinessException(
                    "El email " + datos.getEmail() + " ya está en uso por otro cliente");
        }

        existente.setNombre(datos.getNombre());
        existente.setApellido(datos.getApellido());
        existente.setEmail(datos.getEmail());
        existente.setTelefono(datos.getTelefono());
        existente.setDocumento(datos.getDocumento());
        existente.setTipoDocumento(datos.getTipoDocumento());
        existente.setNacionalidad(datos.getNacionalidad());
        existente.setEstado(datos.getEstado());

        return clienteRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = obtenerPorId(id);
        clienteRepository.delete(cliente);
    }

    @Transactional
    public Cliente cambiarEstado(Long id) {
        Cliente cliente = obtenerPorId(id);
        cliente.setEstado(cliente.getEstado() == Cliente.EstadoCliente.activo
                ? Cliente.EstadoCliente.inactivo
                : Cliente.EstadoCliente.activo);
        return clienteRepository.save(cliente);
    }
}
