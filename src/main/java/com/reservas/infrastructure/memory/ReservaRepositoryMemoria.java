package com.reservas.infrastructure.memory;

import com.reservas.domain.EstadoReserva;
import com.reservas.domain.Reserva;
import com.reservas.repository.ReservaRepository;
import java.util.List;

public class ReservaRepositoryMemoria extends MemoriaBase<Reserva> implements ReservaRepository {
    @Override public synchronized List<Reserva> findByEstado(EstadoReserva estado) {
        return datos.values().stream().filter(r -> r.getEstado() == estado).toList();
    }
    @Override public synchronized List<Reserva> findByUsuarioId(Long usuarioId) {
        return datos.values().stream().filter(r -> r.getUsuario().getId().equals(usuarioId)).toList();
    }
    @Override public synchronized List<Reserva> findByRecursoId(Long recursoId) {
        return datos.values().stream().filter(r -> r.getRecurso().getId().equals(recursoId)).toList();
    }
    @Override public synchronized List<Reserva> findAprobadasPorRecurso(Long recursoId) {
        return datos.values().stream()
                .filter(r -> r.getRecurso().getId().equals(recursoId) && r.getEstado() == EstadoReserva.APROBADA)
                .toList();
    }
}
