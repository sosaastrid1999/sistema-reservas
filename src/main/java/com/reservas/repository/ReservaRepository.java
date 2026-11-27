package com.reservas.repository;

import com.reservas.domain.EstadoReserva;
import com.reservas.domain.Reserva;
import java.util.List;

public interface ReservaRepository extends Repositorio<Reserva> {
    List<Reserva> findByEstado(EstadoReserva estado);
    List<Reserva> findByUsuarioId(Long usuarioId);
    List<Reserva> findByRecursoId(Long recursoId);
    /** Reservas ya aprobadas de un recurso: contra ellas se valida el conflicto de horarios. */
    List<Reserva> findAprobadasPorRecurso(Long recursoId);
}
