package com.reservas.repository;

import com.reservas.domain.EstadoRecurso;
import com.reservas.domain.Recurso;
import java.util.List;

public interface RecursoRepository extends Repositorio<Recurso> {
    List<Recurso> findByEstado(EstadoRecurso estado);
}
