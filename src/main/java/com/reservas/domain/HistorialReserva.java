package com.reservas.domain;

import java.time.LocalDateTime;

/** Registro inmutable de cada cambio de estado (RN-08). */
public class HistorialReserva implements Entidad {
    private Long id;
    private final Reserva reserva;
    private final EstadoReserva estadoAnterior; // null cuando la reserva se crea
    private final EstadoReserva estadoNuevo;
    private final LocalDateTime fechaCambio = LocalDateTime.now();
    private final Usuario usuarioResponsable;

    public HistorialReserva(Reserva reserva, EstadoReserva anterior, EstadoReserva nuevo, Usuario responsable) {
        this.reserva = reserva;
        this.estadoAnterior = anterior;
        this.estadoNuevo = nuevo;
        this.usuarioResponsable = responsable;
    }

    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public Reserva getReserva() { return reserva; }
    public EstadoReserva getEstadoAnterior() { return estadoAnterior; }
    public EstadoReserva getEstadoNuevo() { return estadoNuevo; }
    public LocalDateTime getFechaCambio() { return fechaCambio; }
    public Usuario getUsuarioResponsable() { return usuarioResponsable; }

    @Override public String toString() {
        return "Historial[reserva " + reserva.getId() + ": " + estadoAnterior + " -> " + estadoNuevo
                + " por " + usuarioResponsable.getNombre() + "]";
    }
}
