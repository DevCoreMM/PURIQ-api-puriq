
package com.puriq.api.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Integer idReserva;


	@Column(name = "id_usuario", nullable = false)
    private Integer idUsuario;

    @Column(name = "nombre_paquete", nullable = false, length = 150)
    private String nombrePaquete;

    @Column(name = "fecha_viaje", nullable = false)
    private LocalDate fechaViaje;

    @Column(name = "adultos", nullable = false)
    private Integer adultos = 1;

    @Column(name = "ninos", nullable = false)
    private Integer ninos = 0;

    @Column(name = "hotel", length = 50)
    private String hotel = "Estandar";

    @Column(name = "comidas")
    private Boolean comidas = false;

    @Column(name = "tour_adicional")
    private Boolean tourAdicional = false;

    @Column(name = "precio_unitario", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "precio_total", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal precioTotal;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado = "Pendiente";

    @Column(name = "fecha_reserva",
            insertable = false, updatable = false)
    private LocalDateTime fechaReserva;

    @Column(name = "tipo_tour", nullable = false, length = 40)
    private String tipoTour = "Ninguna";

    public Reserva() {
    }
    

    public Integer getIdReserva() {
		return idReserva;
	}

	public void setIdReserva(Integer idReserva) {
		this.idReserva = idReserva;
	}

	public Integer getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(Integer idUsuario) {
		this.idUsuario = idUsuario;
	}

	public String getNombrePaquete() {
		return nombrePaquete;
	}

	public void setNombrePaquete(String nombrePaquete) {
		this.nombrePaquete = nombrePaquete;
	}

	public LocalDate getFechaViaje() {
		return fechaViaje;
	}

	public void setFechaViaje(LocalDate fechaViaje) {
		this.fechaViaje = fechaViaje;
	}

	public Integer getAdultos() {
		return adultos;
	}

	public void setAdultos(Integer adultos) {
		this.adultos = adultos;
	}

	public Integer getNinos() {
		return ninos;
	}

	public void setNinos(Integer ninos) {
		this.ninos = ninos;
	}

	public String getHotel() {
		return hotel;
	}

	public void setHotel(String hotel) {
		this.hotel = hotel;
	}

	public Boolean getComidas() {
		return comidas;
	}

	public void setComidas(Boolean comidas) {
		this.comidas = comidas;
	}

	public Boolean getTourAdicional() {
		return tourAdicional;
	}

	public void setTourAdicional(Boolean tourAdicional) {
		this.tourAdicional = tourAdicional;
	}

	public BigDecimal getPrecioUnitario() {
		return precioUnitario;
	}

	public void setPrecioUnitario(BigDecimal precioUnitario) {
		this.precioUnitario = precioUnitario;
	}

	public BigDecimal getPrecioTotal() {
		return precioTotal;
	}

	public void setPrecioTotal(BigDecimal precioTotal) {
		this.precioTotal = precioTotal;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public LocalDateTime getFechaReserva() {
		return fechaReserva;
	}

	public void setFechaReserva(LocalDateTime fechaReserva) {
		this.fechaReserva = fechaReserva;
	}

	public String getTipoTour() {
		return tipoTour;
	}

	public void setTipoTour(String tipoTour) {
		this.tipoTour = tipoTour;
	}
}
