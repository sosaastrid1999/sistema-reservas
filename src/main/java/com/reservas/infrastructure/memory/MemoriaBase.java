package com.reservas.infrastructure.memory;

import com.reservas.domain.Entidad;
import com.reservas.repository.Repositorio;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** Persistencia simulada con estructuras de datos. Para pasar a BD relacional solo se cambian estas clases (ver ADR 002). */
abstract class MemoriaBase<T extends Entidad> implements Repositorio<T> {
    protected final Map<Long, T> datos = new LinkedHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override public synchronized T save(T entidad) {
        if (entidad.getId() == null) entidad.setId(secuencia.incrementAndGet());
        datos.put(entidad.getId(), entidad);
        return entidad;
    }
    @Override public synchronized Optional<T> findById(Long id) { return Optional.ofNullable(datos.get(id)); }
    @Override public synchronized List<T> findAll() { return new ArrayList<>(datos.values()); }
}
