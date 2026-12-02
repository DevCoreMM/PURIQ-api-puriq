
package com.puriq.api.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.puriq.api.dto.ReservaRequest;
import com.puriq.api.dto.ReservaAdminRequest;
import com.puriq.api.entity.Reserva;
import com.puriq.api.service.ReservaService;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // GET: Listar reservas
    @GetMapping
    public List<Reserva> listar() {

        return reservaService.listarReservas();
    }

    // GET: Buscar reserva por ID
    @GetMapping("/{id}")
    public ResponseEntity<Reserva> buscar(
            @PathVariable("id") Integer id) {

        return reservaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                    ResponseEntity.notFound().build());
    }

    // GET: Contar reservas
    @GetMapping("/total")
    public Map<String, Long> contar() {

        return Map.of("total",
                reservaService.contarReservas());
    }

    // POST: Registrar reserva
    @PostMapping
    public ResponseEntity<Reserva> registrar(
            @Valid @RequestBody ReservaRequest datos) {

        Reserva reserva = reservaService.registrar(datos);

        URI ubicacion = URI.create(
            "/api/reservas/" + reserva.getIdReserva());

        return ResponseEntity
                .created(ubicacion)
                .body(reserva);
    }

    // PUT: Actualizar reserva
    @PutMapping("/{id}")
    public ResponseEntity<Reserva> actualizar(
            @PathVariable("id") Integer id,
            @Valid @RequestBody ReservaRequest datos) {

        Reserva reserva = reservaService.actualizar(id, datos);

        return ResponseEntity.ok(reserva);
    }

    // PUT: Actualizar reserva como administrador
    @PutMapping("/admin/{id}")
    public ResponseEntity<Reserva> actualizarAdmin(
            @PathVariable("id") Integer id,
            @Valid @RequestBody ReservaAdminRequest datos) {

        Reserva reserva = reservaService.actualizarAdmin(id, datos);

        return ResponseEntity.ok(reserva);
    }

    // DELETE: Eliminar reserva
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable("id") Integer id) {

        reservaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
