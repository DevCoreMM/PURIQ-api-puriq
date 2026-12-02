
package com.puriq.api.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.puriq.api.dto.ReservaRequest;
import com.puriq.api.dto.ReservaAdminRequest;
import com.puriq.api.entity.Reserva;
import com.puriq.api.entity.Usuario;
import com.puriq.api.repository.ReservaRepository;

@Service
@Transactional(readOnly = true)
public class ReservaService {

    private final ReservaRepository reservaRepository;

    private final UsuarioAutenticadoService usuarioService;

    public ReservaService(
            ReservaRepository reservaRepository,
            UsuarioAutenticadoService usuarioService) {

        this.reservaRepository = reservaRepository;
        this.usuarioService = usuarioService;
    }

    private record PaqueteInfo(
            String nombre, BigDecimal precio) {}

    private static final Map<String, PaqueteInfo> PAQUETES = Map.of(

        "paracas", new PaqueteInfo(
            "Paracas y Huacachina", new BigDecimal("899.00")),

        "cusco", new PaqueteInfo(
            "Cusco", new BigDecimal("1999.00")),

        "amazonico", new PaqueteInfo(
            "Amazonía - Iquitos", new BigDecimal("1999.00")),

        "cordillera", new PaqueteInfo(
            "Cordillera Blanca", new BigDecimal("1999.00")),

        "arequipa", new PaqueteInfo(
            "Arequipa y Colca", new BigDecimal("1999.00")),

        "trujillo", new PaqueteInfo(
            "Trujillo Cultural", new BigDecimal("1999.00"))
    );

    // Verificar si el usuario es administrador
    private boolean esAdmin(Usuario usuario) {
        return "ADMIN".equals(usuario.getRol());
    }

    // GET: Listar reservas segun el rol
    public List<Reserva> listarReservas() {

        Usuario usuario = usuarioService.obtenerUsuarioActual();

        if (esAdmin(usuario)) {
            return reservaRepository.findAll();
        }

        return reservaRepository.findByIdUsuario(
                usuario.getIdUsuario());
    }

    // GET: Buscar una reserva autorizada
    public Optional<Reserva> buscarPorId(Integer id) {

        Usuario usuario = usuarioService.obtenerUsuarioActual();

        if (esAdmin(usuario)) {
            return reservaRepository.findById(id);
        }

        return reservaRepository
                .findByIdReservaAndIdUsuario(
                    id, usuario.getIdUsuario());
    }

    // GET: Contar reservas segun el rol
    public long contarReservas() {

        Usuario usuario = usuarioService.obtenerUsuarioActual();

        if (esAdmin(usuario)) {
            return reservaRepository.count();
        }

        return reservaRepository.countByIdUsuario(
                usuario.getIdUsuario());
    }

    // POST: Registrar una reserva propia
    @Transactional
    public Reserva registrar(ReservaRequest datos) {

        Usuario usuario = usuarioService.obtenerUsuarioActual();

        Reserva reserva = new Reserva();

        reserva.setIdUsuario(usuario.getIdUsuario());
        reserva.setEstado("Pendiente");

        asignarDatos(reserva, datos);

        return reservaRepository.save(reserva);
    }

    // PUT: Actualizar una reserva autorizada
    @Transactional
    public Reserva actualizar(
            Integer id, ReservaRequest datos) {

        Reserva reserva = buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Reserva no encontrada"));

        if (!"Pendiente".equalsIgnoreCase(reserva.getEstado())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo se pueden modificar reservas pendientes");
        }

        asignarDatos(reserva, datos);

        return reservaRepository.save(reserva);
    }


 // PUT: Actualizar una reserva como administrador
 @Transactional
 public Reserva actualizarAdmin(
         Integer id, ReservaAdminRequest datos) {

     Usuario usuario = usuarioService.obtenerUsuarioActual();

     // Verificar permisos de administrador
     if (!esAdmin(usuario)) {
         throw new ResponseStatusException(
             HttpStatus.FORBIDDEN,
             "Acceso exclusivo para administradores");
     }

     // Buscar la reserva
     Reserva reserva = reservaRepository.findById(id)
             .orElseThrow(() -> new ResponseStatusException(
                 HttpStatus.NOT_FOUND,
                 "Reserva no encontrada"));

     // Proteger las reservas que ya no estan pendientes
     if (!"Pendiente".equalsIgnoreCase(reserva.getEstado())) {
         throw new ResponseStatusException(
             HttpStatus.CONFLICT,
             "Solo se pueden modificar reservas pendientes");
     }

     // Validar el nuevo estado
     String estado = datos.estado().trim();

     if (!"Pendiente".equals(estado)) {
         throw new ResponseStatusException(
             HttpStatus.BAD_REQUEST,
             "Cambio de estado no permitido");
     }

     // Reutilizar las validaciones y el calculo de precios
     asignarDatos(
         reserva,
         datos.convertirAReservaRequest()
     );

     reserva.setEstado(estado);

     // Guardar los cambios
     return reservaRepository.save(reserva);
 }

    
    // DELETE: Eliminar una reserva autorizada
    @Transactional
    public void eliminar(Integer id) {

        Reserva reserva = buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Reserva no encontrada"));

        if (!"Pendiente".equalsIgnoreCase(reserva.getEstado())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo se pueden eliminar reservas pendientes");
        }

        reservaRepository.delete(reserva);
    }

    // Validaciones y calculo de precios
    private void asignarDatos(
            Reserva reserva, ReservaRequest datos) {

        PaqueteInfo paquete = PAQUETES.get(datos.paquete());

        if (paquete == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Paquete no valido");
        }

        int viajeros = datos.adultos() + datos.ninos();

        if (viajeros > 20) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Maximo 20 viajeros por reserva");
        }

        BigDecimal suplementoHotel = switch (datos.hotel()) {

            case "Estandar" -> BigDecimal.ZERO;

            case "Premium" -> new BigDecimal("100.00");

            case "Lujo" -> new BigDecimal("200.00");

            default -> throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Hotel no valido");
        };

        BigDecimal suplementoComidas = datos.comidas()
                ? new BigDecimal("50.00")
                : BigDecimal.ZERO;

        String tipoTour = switch (datos.tourAdicional()) {

            case 0 -> "Ninguna";

            case 80 -> "Paseo adicional";

            case 120 -> "Actividad de aventura";

            default -> throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Tour no valido");
        };

        BigDecimal suplementoTour =
                BigDecimal.valueOf(datos.tourAdicional());

        BigDecimal precioUnitario = paquete.precio()
                .add(suplementoHotel)
                .add(suplementoComidas)
                .add(suplementoTour);

        BigDecimal precioTotal = precioUnitario.multiply(
                BigDecimal.valueOf(viajeros));

        reserva.setNombrePaquete(paquete.nombre());
        reserva.setFechaViaje(datos.fechaViaje());
        reserva.setAdultos(datos.adultos());
        reserva.setNinos(datos.ninos());
        reserva.setHotel(datos.hotel());
        reserva.setComidas(datos.comidas());
        reserva.setTourAdicional(datos.tourAdicional() > 0);
        reserva.setTipoTour(tipoTour);
        reserva.setPrecioUnitario(precioUnitario);
        reserva.setPrecioTotal(precioTotal);
    }
}
