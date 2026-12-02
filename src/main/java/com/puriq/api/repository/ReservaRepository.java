package com.puriq.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.puriq.api.entity.Reserva;

@Repository
public interface ReservaRepository
        extends JpaRepository<Reserva, Integer> {

    List<Reserva> findByIdUsuario(Integer idUsuario);

    Optional<Reserva> findByIdReservaAndIdUsuario(
            Integer idReserva, Integer idUsuario);

    long countByIdUsuario(Integer idUsuario);
}