package com.reservas.domain;

/** Contrato mínimo de toda entidad persistible. */
public interface Entidad {
    Long getId();
    void setId(Long id);
}
