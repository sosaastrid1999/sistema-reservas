package com.reservas.application.notification;

import com.reservas.domain.Reserva;

public class NotificadorAprobada extends NotificadorReserva {
    @Override protected String construirMensaje(Reserva r) { return "Su reserva #" + r.getId() + " fue APROBADA: " + detalle(r); }
}
