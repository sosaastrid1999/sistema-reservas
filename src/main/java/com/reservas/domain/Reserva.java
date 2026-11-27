package com.reservas.domain;

import com.reservas.domain.exception.ReglaNegocioException;
import java.time.LocalDateTime;

public class Reserva implements Entidad {
    private Long id;
    private final Usuario usuario;
    private final Recurso recurso;
    private final LocalDateTime fechaInicio;
    private final LocalDateTime fechaFin;
    private final String motivo;
    private EstadoReserva estado = EstadoReserva.PENDIENTE;
    private final LocalDateTime fechaCreacion = LocalDateTime.now();

    public Reserva(Usuario usuario, Recurso recurso, LocalDateTime inicio, LocalDateTime fin, String motivo) {
        if (usuario == null || recurso == null) throw new ReglaNegocioException("La reserva requiere un usuario y un recurso existentes");  // RN-01
        if (inicio == null || fin == null) throw new ReglaNegocioException("Las fechas de inicio y fin son obligatorias");
        if (!fin.isAfter(inicio)) throw new ReglaNegocioException("La fecha de fin debe ser posterior a la de inicio");  // RN-02
        this.usuario = usuario;
        this.recurso = recurso;
        this.fechaInicio = inicio;
        this.fechaFin = fin;
        this.motivo = motivo;
    }

    /**
     * Dos intervalos se solapan si cada uno empieza antes de que el otro termine.
     * Con desigualdad estricta, las reservas consecutivas (fin == inicio) NO chocan.
     */
    public boolean solapaCon(Reserva otra) {
        return fechaInicio.isBefore(otra.fechaFin) && fechaFin.isAfter(otra.fechaInicio);
    }

    public double duracionHoras() {
        return java.time.Duration.between(fechaInicio, fechaFin).toMinutes() / 60.0;
    }

    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public Usuario getUsuario() { return usuario; }
    public Recurso getRecurso() { return recurso; }
    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public LocalDateTime getFechaFin() { return fechaFin; }
    public String getMotivo() { return motivo; }
    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    @Override public String toString() {
        return "Reserva[" + id + ", " + recurso.getNombre() + ", " + usuario.getNombre() + ", "
                + fechaInicio + " -> " + fechaFin + ", " + estado + "]";
    }
}
