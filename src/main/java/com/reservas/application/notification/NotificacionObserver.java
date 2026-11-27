package com.reservas.application.notification;

import com.reservas.application.event.CambioEstadoReserva;
import com.reservas.application.event.ReservaObserver;
import com.reservas.domain.EstadoReserva;
import com.reservas.repository.NotificacionRepository;
import java.util.EnumMap;
import java.util.Map;

/** Observador concreto: al cambiar el estado crea (Factory Method) y guarda la notificación (RN-09). */
public class NotificacionObserver implements ReservaObserver {
    private final NotificacionRepository notificaciones;
    private final Map<EstadoReserva, NotificadorReserva> creadores = new EnumMap<>(EstadoReserva.class);

    public NotificacionObserver(NotificacionRepository notificaciones) {
        this.notificaciones = notificaciones;
        creadores.put(EstadoReserva.APROBADA, new NotificadorAprobada());
        creadores.put(EstadoReserva.RECHAZADA, new NotificadorRechazada());
        creadores.put(EstadoReserva.CANCELADA, new NotificadorCancelada());
    }

    @Override public void alCambiarEstado(CambioEstadoReserva evento) {
        NotificadorReserva creador = creadores.get(evento.nuevo());
        if (creador != null) notificaciones.save(creador.crear(evento));
    }
}
