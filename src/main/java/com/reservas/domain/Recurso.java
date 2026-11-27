package com.reservas.domain;

import com.reservas.domain.exception.ReglaNegocioException;

public class Recurso implements Entidad {
    private Long id;
    private String nombre;
    private TipoRecurso tipo;
    private String descripcion;
    private String ubicacion;
    private EstadoRecurso estado = EstadoRecurso.DISPONIBLE;

    public Recurso(String nombre, TipoRecurso tipo, String descripcion, String ubicacion) {
        if (nombre == null || nombre.isBlank()) throw new ReglaNegocioException("El nombre del recurso es obligatorio");
        if (tipo == null) throw new ReglaNegocioException("El tipo de recurso es obligatorio");
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
    }

    public boolean estaDisponible() { return estado == EstadoRecurso.DISPONIBLE; }

    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public TipoRecurso getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
    public String getUbicacion() { return ubicacion; }
    public EstadoRecurso getEstado() { return estado; }
    public void setEstado(EstadoRecurso estado) { this.estado = estado; }

    /** Modifica los datos descriptivos del recurso. */
    public void actualizar(String nombre, TipoRecurso tipo, String descripcion, String ubicacion) {
        if (nombre == null || nombre.isBlank()) throw new ReglaNegocioException("El nombre del recurso es obligatorio");
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
    }

    @Override public String toString() { return "Recurso[" + id + ", " + nombre + ", " + tipo + ", " + estado + "]"; }
}
