package com.reservas.application.notification;

import com.reservas.domain.Reserva;

public class NotificadorRechazada extends NotificadorReserva {
    @Override protected String construirMensaje(Reserva r) { return "Su reserva #" + r.getId() + " fue RECHAZADA: " + detalle(r); }
}
