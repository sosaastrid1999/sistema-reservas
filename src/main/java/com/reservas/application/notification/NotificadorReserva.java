package com.reservas.application.notification;

import com.reservas.application.event.CambioEstadoReserva;
import com.reservas.domain.Notificacion;
import com.reservas.domain.Reserva;

/**
 * PATRÓN FACTORY METHOD (creacional). Creador abstracto: define el esqueleto para crear una Notificacion
 * y delega en las subclases el factory method {@link #construirMensaje(Reserva)}.
 */
public abstract class NotificadorReserva {

    public final Notificacion crear(CambioEstadoReserva evento) {
        Reserva r = evento.reserva();
        return new Notificacion(r.getUsuario(), r, construirMensaje(r), evento.nuevo());
    }

    /** Factory method: cada subclase decide el contenido de la notificación. */
    protected abstract String construirMensaje(Reserva reserva);

    protected String detalle(Reserva r) {
        return r.getRecurso().getNombre() + " del " + r.getFechaInicio() + " al " + r.getFechaFin();
    }
}
