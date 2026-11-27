package com.reservas.infrastructure.memory;

import com.reservas.domain.EstadoRecurso;
import com.reservas.domain.Recurso;
import com.reservas.repository.RecursoRepository;
import java.util.List;

public class RecursoRepositoryMemoria extends MemoriaBase<Recurso> implements RecursoRepository {
    @Override public synchronized List<Recurso> findByEstado(EstadoRecurso estado) {
        return datos.values().stream().filter(r -> r.getEstado() == estado).toList();
    }
}
