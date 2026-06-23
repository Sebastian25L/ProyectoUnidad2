package com.hotelreservas.controller;

import com.hotelreservas.entity.Habitacion;
import com.hotelreservas.entity.Reserva;
import com.hotelreservas.service.HabitacionService;
import com.hotelreservas.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes", description = "Endpoints de reporte en formato JSON y XML")
public class ReporteController {

    private final HabitacionService habitacionService;
    private final ReservaService reservaService;

    /**
     * Reporte de habitaciones disponibles en formato JSON.
     * GET /api/reportes/habitaciones-disponibles
     */
    @GetMapping(value = "/habitaciones-disponibles",
                produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Reporte de habitaciones disponibles (JSON)")
    public ResponseEntity<ReporteHabitaciones> disponiblesJson() {
        return ResponseEntity.ok(buildReporte());
    }

    /**
     * Reporte de habitaciones disponibles en formato XML.
     * GET /api/reportes/habitaciones-disponibles/xml
     *
     * Demuestra que la API puede devolver XML además de JSON.
     */
    @GetMapping(value = "/habitaciones-disponibles/xml",
                produces = MediaType.APPLICATION_XML_VALUE)
    @Operation(summary = "Reporte de habitaciones disponibles (XML)")
    public ResponseEntity<ReporteHabitaciones> disponiblesXml() {
        return ResponseEntity.ok(buildReporte());
    }

    /**
     * Resumen general del hotel en JSON.
     * GET /api/reportes/resumen
     */
    @GetMapping(value = "/resumen", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Resumen general del hotel (JSON)")
    public ResponseEntity<ResumenHotel> resumen() {
        List<Habitacion> todas = habitacionService.obtenerTodas();
        long disponibles  = todas.stream().filter(h -> h.getEstado() == Habitacion.EstadoHabitacion.disponible).count();
        long ocupadas     = todas.stream().filter(h -> h.getEstado() == Habitacion.EstadoHabitacion.ocupada).count();
        long mantenimiento= todas.stream().filter(h -> h.getEstado() == Habitacion.EstadoHabitacion.mantenimiento).count();
        long reservadas   = todas.stream().filter(h -> h.getEstado() == Habitacion.EstadoHabitacion.reservada).count();

        List<Reserva> reservas = reservaService.obtenerTodas();
        long pendientes   = reservas.stream().filter(r -> r.getEstado() == Reserva.EstadoReserva.pendiente).count();
        long confirmadas  = reservas.stream().filter(r -> r.getEstado() == Reserva.EstadoReserva.confirmada).count();
        long enCurso      = reservas.stream().filter(r -> r.getEstado() == Reserva.EstadoReserva.en_curso).count();
        Double ingresos   = reservaService.ingresosTotales();

        ResumenHotel resumen = new ResumenHotel();
        resumen.setFecha(LocalDate.now().toString());
        resumen.setTotalHabitaciones((long) todas.size());
        resumen.setHabitacionesDisponibles(disponibles);
        resumen.setHabitacionesOcupadas(ocupadas);
        resumen.setHabitacionesMantenimiento(mantenimiento);
        resumen.setHabitacionesReservadas(reservadas);
        resumen.setTotalReservas((long) reservas.size());
        resumen.setReservasPendientes(pendientes);
        resumen.setReservasConfirmadas(confirmadas);
        resumen.setReservasEnCurso(enCurso);
        resumen.setIngresosTotales(ingresos != null ? ingresos : 0.0);

        return ResponseEntity.ok(resumen);
    }

    // Construye el reporte de habitaciones
    private ReporteHabitaciones buildReporte() {
        List<Habitacion> disponibles = habitacionService.obtenerDisponibles();
        List<HabitacionResumen> items = disponibles.stream().map(h -> {
            HabitacionResumen r = new HabitacionResumen();
            r.setId(h.getId());
            r.setNumero(h.getNumero());
            r.setTipo(h.getTipo().name());
            r.setPiso(h.getPiso());
            r.setCapacidad(h.getCapacidad());
            r.setPrecioPorNoche(h.getPrecioPorNoche());
            return r;
        }).collect(Collectors.toList());

        ReporteHabitaciones reporte = new ReporteHabitaciones();
        reporte.setFecha(LocalDate.now().toString());
        reporte.setTotal(items.size());
        reporte.setHabitaciones(items);
        return reporte;
    }

    // ─── Clases de respuesta ──────────────────────────────────────────────────

    @Data
    @XmlRootElement(name = "reporte")
    public static class ReporteHabitaciones {
        @XmlElement private String fecha;
        @XmlElement private int total;
        @XmlElement(name = "habitacion") private List<HabitacionResumen> habitaciones;
    }

    @Data
    @XmlRootElement(name = "habitacion")
    public static class HabitacionResumen {
        @XmlElement private Long id;
        @XmlElement private String numero;
        @XmlElement private String tipo;
        @XmlElement private Integer piso;
        @XmlElement private Integer capacidad;
        @XmlElement private Double precioPorNoche;
    }

    @Data
    @XmlRootElement(name = "resumen")
    public static class ResumenHotel {
        @XmlElement private String fecha;
        @XmlElement private Long totalHabitaciones;
        @XmlElement private Long habitacionesDisponibles;
        @XmlElement private Long habitacionesOcupadas;
        @XmlElement private Long habitacionesMantenimiento;
        @XmlElement private Long habitacionesReservadas;
        @XmlElement private Long totalReservas;
        @XmlElement private Long reservasPendientes;
        @XmlElement private Long reservasConfirmadas;
        @XmlElement private Long reservasEnCurso;
        @XmlElement private Double ingresosTotales;
    }
}
