package com.reservas.repository;

import com.reservas.domain.HistorialReserva;
import java.util.List;

public interface HistorialRepository extends Repositorio<HistorialReserva> {
    List<HistorialReserva> findByReservaId(Long reservaId);
}
