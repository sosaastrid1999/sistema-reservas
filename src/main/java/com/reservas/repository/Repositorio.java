package com.reservas.repository;

import com.reservas.domain.Entidad;
import java.util.List;
import java.util.Optional;

/** Contrato genérico del patrón Repository. La lógica de negocio solo depende de estas interfaces. */
public interface Repositorio<T extends Entidad> {
    T save(T entidad);
    Optional<T> findById(Long id);
    List<T> findAll();
}
