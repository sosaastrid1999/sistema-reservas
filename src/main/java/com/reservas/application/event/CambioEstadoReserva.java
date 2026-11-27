package com.reservas.application.event;

import com.reservas.domain.EstadoReserva;
import com.reservas.domain.Reserva;
import com.reservas.domain.Usuario;

/** Evento que se publica cada vez que cambia el estado de una reserva. */
public record CambioEstadoReserva(Reserva reserva, EstadoReserva anterior, EstadoReserva nuevo, Usuario responsable) { }
