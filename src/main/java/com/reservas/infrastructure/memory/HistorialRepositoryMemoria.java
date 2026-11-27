package com.reservas.infrastructure.memory;

import com.reservas.domain.HistorialReserva;
import com.reservas.repository.HistorialRepository;
import java.util.List;

public class HistorialRepositoryMemoria extends MemoriaBase<HistorialReserva> implements HistorialRepository {
    @Override public synchronized List<HistorialReserva> findByReservaId(Long reservaId) {
        return datos.values().stream().filter(h -> h.getReserva().getId().equals(reservaId)).toList();
    }
}
