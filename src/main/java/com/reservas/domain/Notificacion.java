package com.reservas.domain;

import java.time.LocalDateTime;

public class Notificacion implements Entidad {
    private Long id;
    private final Usuario usuario;
    private final Reserva reserva;
    private final String mensaje;
    private final LocalDateTime fecha = LocalDateTime.now();
    private final EstadoReserva estadoReserva;

    public Notificacion(Usuario usuario, Reserva reserva, String mensaje, EstadoReserva estadoReserva) {
        this.usuario = usuario;
        this.reserva = reserva;
        this.mensaje = mensaje;
        this.estadoReserva = estadoReserva;
    }

    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public Usuario getUsuario() { return usuario; }
    public Reserva getReserva() { return reserva; }
    public String getMensaje() { return mensaje; }
    public LocalDateTime getFecha() { return fecha; }
    public EstadoReserva getEstadoReserva() { return estadoReserva; }

    @Override public String toString() { return "Notificación para " + usuario.getNombre() + ": " + mensaje; }
}
